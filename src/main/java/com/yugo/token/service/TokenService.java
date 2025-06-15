package com.yugo.token.service;

import com.yugo.token.dto.TokenPayload;
import com.yugo.token.exception.InvalidTokenException;
import com.yugo.token.model.AuditLog;
import com.yugo.token.model.TapDevice;
import com.yugo.token.model.UserToken;
import com.yugo.token.repository.TapDeviceRepository;
import com.yugo.token.repository.UserTokenRepository;
import com.yugo.token.util.HashUtils;
import com.yugo.token.util.TokenGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenService {
    private final TapDeviceRepository tapDeviceRepository;
    private final UserTokenRepository userTokenRepository;
    private final AuditService auditService;
    private final CryptoService cryptoService;
    private final RedisTemplate<String, String> redisTemplate;
    private final HashUtils hashUtils;
    private final TokenGenerator tokenGenerator;

    @Transactional
    public UUID validateToken(String rawToken, String deviceId) {
        try {
            // 1. Parse token components
            String[] tokenParts = rawToken.split("\\.");
            if (tokenParts.length != 3) {
                throw new InvalidTokenException("Invalid token format");
            }

            String header = tokenParts[0];
            String payload = tokenParts[1];
            String signature = tokenParts[2];

            // 2. Decode payload
            String decodedPayload = new String(Base64.getUrlDecoder().decode(payload));
            TokenPayload tokenPayload = TokenPayload.fromJson(decodedPayload);

            // 3. Check token expiration
            if (tokenPayload.getExp() < Instant.now().getEpochSecond()) {
                auditService.logValidationFailure(
                        tokenPayload.getUserId(),
                        deviceId,
                        hashUtils.sha256(rawToken),
                        "Token expired"
                );
                throw new InvalidTokenException("Token expired");
            }

            // 4. Check for replay attacks
            String nonceKey = "token_nonce:" + tokenPayload.getJti();
            if (Boolean.TRUE.equals(redisTemplate.hasKey(nonceKey))) {
                auditService.logValidationFailure(
                        tokenPayload.getUserId(),
                        deviceId,
                        hashUtils.sha256(rawToken),
                        "Replay attack detected"
                );
                throw new InvalidTokenException("Possible replay attack");
            }

            // 5. Check bloom filter for revocation
            if (Boolean.TRUE.equals(
                    redisTemplate.opsForValue().get("revoked:" + hashUtils.sha256Hex(rawToken)))) {
                auditService.logValidationFailure(
                        tokenPayload.getUserId(),
                        deviceId,
                        hashUtils.sha256(rawToken),
                        "Token revoked"
                );
                throw new InvalidTokenException("Token revoked");
            }

            // 6. Get device public key
            TapDevice device = tapDeviceRepository.findByDeviceId(deviceId)
                    .orElseThrow(() -> new InvalidTokenException("Device not found"));

            if (!device.isActive()) {
                throw new InvalidTokenException("Device inactive");
            }

            // 7. Verify ECDSA signature
            String signingInput = header + "." + payload;
            if (!cryptoService.verifyECDSASignature(
                    signingInput,
                    signature,
                    device.getPublicKey(),
                    device.getCurveType())) {
                auditService.logValidationFailure(
                        tokenPayload.getUserId(),
                        deviceId,
                        hashUtils.sha256(rawToken),
                        "Invalid signature"
                );
                throw new InvalidTokenException("Invalid signature");
            }

            // 8. Check token in database
            byte[] tokenHash = hashUtils.sha256(rawToken);
            userTokenRepository.findValidToken(
                    tokenHash,
                    deviceId,
                    Instant.now()
            ).orElseThrow(() -> new InvalidTokenException("Token not found in database"));

            // 9. Mark nonce as used
            redisTemplate.opsForValue().set(
                    nonceKey,
                    "used",
                    2,
                    TimeUnit.MINUTES
            );

            // 10. Log successful validation
            auditService.logValidationSuccess(
                    tokenPayload.getUserId(),
                    deviceId,
                    tokenHash
            );

            return tokenPayload.getUserId();
        } catch (InvalidTokenException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }



}