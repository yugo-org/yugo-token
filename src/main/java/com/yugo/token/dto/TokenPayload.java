package com.yugo.token.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yugo.token.exception.InvalidTokenException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Base64;
import java.util.UUID;

@Data
@Slf4j
public class TokenPayload {
    private UUID userId;       // sub
    private String jti;        // token id
    private long iat;          // issued at (epoch seconds)
    private long exp;          // expires at (epoch seconds)
    private String did;        // device id
    private String nonce;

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
        if (userId == null || jti == null || did == null || exp <= iat || nonce == null) {
            throw new IllegalArgumentException("Invalid token payload");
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
