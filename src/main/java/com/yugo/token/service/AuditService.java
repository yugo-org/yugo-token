package com.yugo.token.service;

import com.yugo.token.model.AuditLog;
import com.yugo.token.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void logValidationSuccess(UUID userId, String deviceId, byte[] tokenHash) {
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .deviceId(deviceId)
                .tokenHash(tokenHash)
                .eventType("TOKEN_VALIDATION")
                .success(true)
                .occurredAt(Instant.now())
                .build();

        auditLogRepository.save(log);
    }

    @Transactional
    public void logValidationFailure(UUID userId, String deviceId, byte[] tokenHash, String reason) {
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .deviceId(deviceId)
                .tokenHash(tokenHash)
                .eventType("TOKEN_VALIDATION")
                .success(false)
                .message(reason)
                .occurredAt(Instant.now())
                .build();

        auditLogRepository.save(log);
    }

    @Transactional
    public void logRevocation(UUID userId, String deviceId, byte[] tokenHash, String revokedBy, String reason) {
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .deviceId(deviceId)
                .tokenHash(tokenHash)
                .eventType("TOKEN_REVOKED")
                .success(true)
                .message("Revoked by: " + revokedBy + ", Reason: " + reason)
                .occurredAt(Instant.now())
                .build();

        auditLogRepository.save(log);
    }
}