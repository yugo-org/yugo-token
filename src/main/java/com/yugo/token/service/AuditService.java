package com.yugo.token.service;

import com.yugo.token.model.AuditLog;
import com.yugo.token.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void logValidationSuccess(UUID userId, String deviceId, byte[] tokenHash) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("device_id", deviceId);
        metadata.put("user_id", userId != null ? userId.toString() : "anonymous");
        metadata.put("token_hash", tokenHash != null ? new String(tokenHash) : "null");

         // Create an audit log entry
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .deviceId(deviceId)
                .tokenHash(tokenHash)
                .eventType("TOKEN_VALIDATION")
                .success(true)
                .metadata(metadata) // Use an empty JSON object for metadata
                .occurredAt(Instant.now())
                .build();

        auditLogRepository.save(log);
    }

    @Transactional
    public void logValidationFailure(UUID userId, String deviceId, byte[] tokenHash, String reason) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("device_id", deviceId);
        metadata.put("user_id", userId != null ? userId.toString() : "anonymous");
        metadata.put("token_hash", tokenHash != null ? new String(tokenHash) : "null");
        metadata.put("reason", reason);

        AuditLog log = AuditLog.builder()
                .userId(userId)
                .deviceId(deviceId)
                .tokenHash(tokenHash)
                .metadata(metadata)
                .eventType("TOKEN_VALIDATION")
                .success(false)
                .message(reason)
                .occurredAt(Instant.now())
                .build();

        auditLogRepository.save(log);
    }

    @Transactional
    public void logRevocation(UUID userId, String deviceId, byte[] tokenHash, String revokedBy, String reason) {

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("device_id", deviceId);
        metadata.put("user_id", userId != null ? userId.toString() : "anonymous");
        metadata.put("token_hash", tokenHash != null ? new String(tokenHash) : "null");
        metadata.put("revoked_by", revokedBy);
        metadata.put("reason", reason);
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .deviceId(deviceId)
                .tokenHash(tokenHash)
                .metadata(metadata) // Use an empty JSON object for metadata
                .eventType("TOKEN_REVOKED")
                .success(true)
                .message("Revoked by: " + revokedBy + ", Reason: " + reason)
                .occurredAt(Instant.now())
                .build();

        auditLogRepository.save(log);
    }

}