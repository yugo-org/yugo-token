CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "postgis";

-- Tap Devices Table
CREATE TABLE tap_devices (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             device_id VARCHAR(100) UNIQUE NOT NULL,
                             device_name VARCHAR(100),
                             bus_id UUID NOT NULL REFERENCES buses(id),
                             public_key TEXT NOT NULL,
                             curve_type VARCHAR(50) NOT NULL DEFAULT 'P-256',
                             key_version INTEGER NOT NULL DEFAULT 1,
                             hsm_key_identifier TEXT,
                             is_active BOOLEAN NOT NULL DEFAULT TRUE,
                             created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                             updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                             CONSTRAINT valid_curve_type CHECK (curve_type IN ('P-256', 'P-384', 'P-521'))
);

CREATE INDEX idx_tap_devices_active ON tap_devices (is_active);
CREATE INDEX idx_tap_devices_bus_id ON tap_devices (bus_id);
CREATE INDEX idx_tap_devices_active ON tap_devices (is_active);

-- User Tokens Table
CREATE TABLE user_tokens (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             user_id UUID NOT NULL,
                             token_hash BYTEA NOT NULL,
                             nonce UUID NOT NULL,
                             device_id VARCHAR(100) NOT NULL,
                             issued_at TIMESTAMPTZ NOT NULL,
                             expires_at TIMESTAMPTZ NOT NULL,
                             created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                             CONSTRAINT token_hash_unique UNIQUE (token_hash),
                             CONSTRAINT no_raw_tokens CHECK (token_hash IS NOT NULL),
                             CONSTRAINT reasonable_expiry CHECK (expires_at <= issued_at + INTERVAL '6 hours')
    );

CREATE INDEX idx_user_tokens_validation ON user_tokens (token_hash, expires_at, device_id);
CREATE INDEX idx_user_tokens_user_id ON user_tokens (user_id);

-- Audit Logs Table (Partitioned)
CREATE TABLE audit_logs (
                            id UUID DEFAULT gen_random_uuid(),
                            user_id UUID,
                            token_hash BYTEA,
                            event_type VARCHAR(50) NOT NULL,
                            device_id VARCHAR(100),
                            success BOOLEAN NOT NULL DEFAULT TRUE,
                            message TEXT,
                            client_ip INET,
                            metadata JSONB,
                            occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                            PRIMARY KEY (id, occurred_at)
) PARTITION BY RANGE (occurred_at);

CREATE TABLE buses (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       bus_number VARCHAR(50) UNIQUE NOT NULL,
                       name VARCHAR(100) NOT NULL,
                       route_id UUID,
                       description TEXT,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Create default partition
CREATE TABLE audit_logs_default PARTITION OF audit_logs DEFAULT;

CREATE TABLE device_provision_tokens (
                                         token UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                         description TEXT,
                                         created_by UUID,
                                         created_at TIMESTAMP DEFAULT now(),
                                         expires_at TIMESTAMP NOT NULL,
                                         used BOOLEAN DEFAULT FALSE,
                                         used_at TIMESTAMP,
                                         assigned_device_id UUID REFERENCES tap_devices(id)
);



-- Function to create monthly partitions
CREATE OR REPLACE FUNCTION create_audit_partitions()
RETURNS VOID AS $$
BEGIN
EXECUTE format(
        'CREATE TABLE IF NOT EXISTS audit_logs_%s PARTITION OF audit_logs
         FOR VALUES FROM (%L) TO (%L)',
        to_char(NOW() + INTERVAL '1 month', 'YYYY_MM'),
        date_trunc('month', NOW() + INTERVAL '1 month'),
        date_trunc('month', NOW() + INTERVAL '2 month')
        );

-- Create indexes on new partition
EXECUTE format(
        'CREATE INDEX idx_audit_logs_token_hash_%s ON audit_logs_%s (token_hash)',
        to_char(NOW() + INTERVAL '1 month', 'YYYY_MM'),
        to_char(NOW() + INTERVAL '1 month', 'YYYY_MM')
        );

EXECUTE format(
        'CREATE INDEX idx_audit_logs_user_id_%s ON audit_logs_%s (user_id)',
        to_char(NOW() + INTERVAL '1 month', 'YYYY_MM'),
        to_char(NOW() + INTERVAL '1 month', 'YYYY_MM')
        );
END;
$$ LANGUAGE plpgsql;

-- Initial partition creation
SELECT create_audit_partitions();

-- Create view for revoked tokens
CREATE VIEW revoked_tokens AS
SELECT
    token_hash,
    occurred_at AS revoked_at,
    metadata->>'reason' AS reason,
        metadata->>'revoked_by' AS revoked_by
        FROM audit_logs
        WHERE event_type = 'TOKEN_REVOKED';