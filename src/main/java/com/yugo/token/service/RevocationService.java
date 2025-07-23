package com.yugo.token.service;

import com.yugo.token.util.HashUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RevocationService {

    private final RedisTemplate<String, String> redisTemplate;
    private final AuditService auditService;
    private final HashUtils hashUtils;

    // Default token revocation TTL for Redis
    private static final Duration REVOCATION_TTL = Duration.ofHours(24);

    @Transactional
    public void revokeToken(String rawToken, UUID userId, UUID deviceId, String reason, InetAddress clientIp) {
        byte[] tokenHash = hashUtils.sha256(rawToken);
        String tokenHashHex = hashUtils.sha256Hex(rawToken);

        // Save revocation in Redis for fast access
        String redisKey = "revoked:" + tokenHashHex;
        redisTemplate.opsForValue().set(redisKey, "revoked", REVOCATION_TTL);

        // Use AuditService for DB persistence
        auditService.logRevocation(userId, deviceId.toString(), tokenHash, userId != null ? userId.toString() : "system", reason);
    }

    public boolean isRevoked(String rawToken) {
        String tokenHashHex = hashUtils.sha256Hex(rawToken);
        return Boolean.TRUE.equals(redisTemplate.hasKey("revoked:" + tokenHashHex));
    }
}
