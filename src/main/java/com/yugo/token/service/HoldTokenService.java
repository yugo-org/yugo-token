package com.yugo.token.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yugo.token.exception.InvalidTokenException;
import com.yugo.token.exception.TokenGenerationException;
import com.yugo.token.util.QrCryptoUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.PrivateKey;
import java.security.PublicKey;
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
    private final PublicKey qrPublicKey;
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

    /**
     * Verify a ticket token: ECDSA signature + expiry + type. Unlike a one-shot QR token
     * a ticket is presented many times until its value is spent, so there is no
     * replay/nonce check here — the draw-down against the hold is what bounds usage.
     */
    public com.yugo.token.dto.response.HoldTokenClaims verifyHoldToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new InvalidTokenException("Invalid ticket format");
            }
            String signingInput = parts[0] + "." + parts[1];
            byte[] sigBytes = Base64.getUrlDecoder().decode(parts[2]);

            if (!QrCryptoUtils.verifyConcat(signingInput, sigBytes, qrPublicKey)) {
                throw new InvalidTokenException("Ticket signature is not valid");
            }

            JsonNode p = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            if (!"HOLD".equals(p.path("src").asText())) {
                throw new InvalidTokenException("Not a ticket token");
            }
            long exp = p.path("exp").asLong();
            if (exp > 0 && Instant.now().getEpochSecond() > exp) {
                throw new InvalidTokenException("Ticket has expired");
            }
            return new com.yugo.token.dto.response.HoldTokenClaims(
                    UUID.fromString(p.path("uid").asText()),
                    UUID.fromString(p.path("hid").asText()),
                    new BigDecimal(p.path("amt").asText("0")),
                    p.path("iat").asLong(),
                    exp);
        } catch (InvalidTokenException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Ticket verification failed: {}", e.getMessage());
            throw new InvalidTokenException("Ticket could not be verified");
        }
    }
}
