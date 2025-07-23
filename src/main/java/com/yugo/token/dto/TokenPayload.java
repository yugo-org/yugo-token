package com.yugo.token.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yugo.token.exception.InvalidTokenException;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Base64;
import java.util.UUID;

@Data
@Slf4j
public class TokenPayload {

    @Schema(description = "UUID of the user (subject)", required = true, format = "uuid")
    private UUID userId;

    @Schema(description = "Token ID (JWT ID)", required = true)
    private String jti;

    @Schema(description = "Issued at timestamp (epoch seconds)", required = true, example = "1717430400")
    private long iat;

    @Schema(description = "Expiration timestamp (epoch seconds)", required = true, example = "1717434000")
    private long exp;

    @Schema(description = "Device ID", required = true)
    private String did;

    @Schema(description = "Random nonce for replay protection", required = true)
    private String nonce;

    @Schema(description = "Source of the token, e.g., 'qr' for QR tokens", required = true)
    private String source;


    private static final ObjectMapper mapper = new ObjectMapper();

    public static TokenPayload fromJson(String base64Payload) {
        try {

            String padded = base64Payload + "=".repeat((4 - base64Payload.length() % 4) % 4);
            String json = new String(Base64.getUrlDecoder().decode(padded));
            log.debug("Decoded token JSON: {}", json);
            TokenPayloadRaw raw = mapper.readValue(json, TokenPayloadRaw.class);

            TokenPayload payload = new TokenPayload();
            payload.setUserId(UUID.fromString(raw.sub));
            payload.setJti(raw.jti);
            payload.setIat(raw.iat);
            payload.setExp(raw.exp);
            payload.setDid(raw.did);
            payload.setNonce(raw.nonce);
            return payload;
        } catch (Exception e) {
            log.error("Failed to parse token payload. Base64: {}", base64Payload, e);
            throw new InvalidTokenException("Invalid token payload" + e.getMessage());
        }
    }

    public void validate() {
        if (userId == null || jti == null || did == null || exp <= iat || nonce == null || source.isEmpty()) {
            throw new IllegalArgumentException("Invalid token payload");
        }
        if (!source.equals("QR") && !source.equals("NFC")) {
            throw new InvalidTokenException("Invalid token source");
        }
    }



    private static class TokenPayloadRaw {
        public String sub;
        public String jti;
        public long iat;
        public long exp;
        public String did;
        public String nonce;
    }
}
