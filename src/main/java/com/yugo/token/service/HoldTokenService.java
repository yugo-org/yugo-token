package com.yugo.token.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yugo.token.exception.TokenGenerationException;
import com.yugo.token.util.QrCryptoUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.PrivateKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class HoldTokenService {

    private final PrivateKey qrPrivateKey;
    private final ObjectMapper objectMapper;

    /**
     * Issues an ECDSA-signed hold token. Passenger stores this locally and presents
     * at boarding — conductor verifies signature offline without any backend call.
     *
     * Payload claims:
     *   uid          — user UUID
     *   hid          — hold UUID (matches wallet_holds.hold_id)
     *   amt          — locked amount in NPR
     *   src          — "HOLD"
     *   iat / exp    — issued-at / expiry (epoch seconds)
     */
    public String generateHoldToken(UUID userId, UUID holdId, BigDecimal lockedAmount, int validityHours) {
        try {
            long iat = Instant.now().getEpochSecond();
            long exp = Instant.now().plus(validityHours, ChronoUnit.HOURS).getEpochSecond();

            Map<String, Object> header = Map.of("alg", "ES256", "typ", "HOLD");
            Map<String, Object> payload = Map.of(
                    "uid",  userId.toString(),
                    "hid",  holdId.toString(),
                    "amt",  lockedAmount,
                    "src",  "HOLD",
                    "iat",  iat,
                    "exp",  exp
            );

            String headerEncoded  = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(objectMapper.writeValueAsBytes(header));
            String payloadEncoded = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(objectMapper.writeValueAsBytes(payload));
            String signingInput = headerEncoded + "." + payloadEncoded;

            byte[] sig = QrCryptoUtils.signConcat(signingInput, qrPrivateKey);
            String encodedSig = Base64.getUrlEncoder().withoutPadding().encodeToString(sig);

            return signingInput + "." + encodedSig;
        } catch (Exception e) {
            log.error("Hold token generation failed for user={} hold={}", userId, holdId, e);
            throw new TokenGenerationException("Hold token generation failed");
        }
    }
}
