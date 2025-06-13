package com.yugo.token.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.net.InetAddress;
import java.time.Instant;
import java.util.UUID;

@Entity
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid DEFAULT gen_random_uuid()")
    private Long id;

    @Column(name = "user_id", nullable = false, columnDefinition = "uuid")
    private UUID userId;

    @Column(name = "token_hash", columnDefinition = "BYTEA")
    @JdbcTypeCode(SqlTypes.BINARY)
    private byte[] tokenHash;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    @Column(name = "success", nullable = false)
    private Boolean success;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "client_ip",columnDefinition = "INET")
    private InetAddress clintIp;

    @Column(columnDefinition = "JSONB")
    private String metadata;

    @Column(name = "occurred_at", updatable = false, nullable = false)
    private Instant occurredAt;

    @PrePersist
    protected void onCreate() {
            occurredAt = Instant.now();
    }






}
