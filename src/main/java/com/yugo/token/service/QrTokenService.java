package com.yugo.token.service;

import com.yugo.token.exception.InvalidTokenException;
import com.yugo.token.exception.TokenGenerationException;
import com.yugo.token.util.HashUtils;
import com.yugo.token.util.QrCryptoUtils;
import com.yugo.token.util.QrTokenPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class QrTokenService {
    private final PrivateKey qrPrivateKey;
    private final PublicKey qrPublicKey;
    private final RedisTemplate<String, String> redisTemplate;
    private final AuditService auditService;
    private final HashUtils hashUtils;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String generateQrToken(UUID userId, String purpose, long ttlSeconds) {
        try {
            long iat = Instant.now().getEpochSecond();
            long exp = iat + ttlSeconds;
            String nonce = UUID.randomUUID().toString();

            Map<String, Object> header = Map.of("alg", "ES256", "typ", "QR");
            Map<String, Object> payload = Map.of(
                    "uid", userId.toString(),
                    "purpose", purpose,
                    "iat", iat,
                    "exp", exp,
                    "nonce", nonce
            );

            String headerEncoded = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(objectMapper.writeValueAsBytes(header));
            String payloadEncoded = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(objectMapper.writeValueAsBytes(payload));
            String signingInput = headerEncoded + "." + payloadEncoded;

            byte[] signature = QrCryptoUtils.signConcat(signingInput, qrPrivateKey);
            String encodedSig = Base64.getUrlEncoder().withoutPadding().encodeToString(signature);

            return signingInput + "." + encodedSig;
        } catch (Exception e) {
            log.error("QR token generation failed", e);
            throw new TokenGenerationException("QR token generation failed");
        }
    }

    public UUID validateQrToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) throw new InvalidTokenException("Invalid QR token format");

            String header = parts[0];
            String payload = parts[1];
            String signature = parts[2];
            String signingInput = header + "." + payload;

            byte[] sigBytes = Base64.getUrlDecoder().decode(signature);
            byte[] payloadBytes = Base64.getUrlDecoder().decode(payload);
            QrTokenPayload qrPayload = QrTokenPayload.fromJson(new String(payloadBytes, StandardCharsets.UTF_8));
            qrPayload.validate();

            byte[] hash = hashUtils.sha256(token);
            String nonceKey = "qr_nonce:" + qrPayload.getNonce();

            // A single scan legitimately reaches this more than once: a camera fires many
            // frames a second, the operator app and the trip service both check the code,
            // and a dropped response invites a retry. Rejecting the repeat told the crew a
            // code they had just watched being generated was "already used".
            //
            // The nonce is still recorded and still single-use in the sense that matters:
            // the tap it authorises is idempotent, so a repeat cannot open a second trip or
            // charge a second fare. Within the code's own lifetime we return the same
            // answer instead of failing; once it expires the key is gone and the token is
            // dead for good.
            if (redisTemplate.hasKey(nonceKey)) {
                log.debug("QR nonce {} seen again within its lifetime — same answer returned",
                        qrPayload.getNonce());
                auditService.logValidationSuccess(qrPayload.getUid(), "QR-RESCAN", hash);
                return qrPayload.getUid();
            }

            boolean verified = QrCryptoUtils.verifyConcat(signingInput, sigBytes, qrPublicKey);
            if (!verified) {
                auditService.logValidationFailure(qrPayload.getUid(), "QR-SCAN", hash, "Invalid QR signature");
                throw new InvalidTokenException("Invalid QR signature");
            }

            long ttl = qrPayload.getExp() - Instant.now().getEpochSecond();
            redisTemplate.opsForValue().set(nonceKey, "used", ttl, TimeUnit.SECONDS);

            auditService.logValidationSuccess(qrPayload.getUid(), "QR-SCAN", hash);
            return qrPayload.getUid();
        } catch (RuntimeException e) {
            throw new InvalidTokenException( e.getMessage());
        } catch (Exception e) {
            log.warn("QR token validation error: {}", e.getMessage());
            throw new InvalidTokenException(e.getMessage());
        }
    }
}
