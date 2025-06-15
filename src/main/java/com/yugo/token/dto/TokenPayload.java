package com.yugo.token.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class TokenPayload {
    private UUID userId;       // sub
    private String jti;        // token id
    private long iat;          // issued at (epoch seconds)
    private long exp;          // expires at (epoch seconds)
    private String did;        // device id

    private static final ObjectMapper mapper = new ObjectMapper();

    public static TokenPayload fromJson(String json) {
        try {
            // parse JSON string to TokenPayload
            TokenPayloadRaw raw = mapper.readValue(json, TokenPayloadRaw.class);

            TokenPayload payload = new TokenPayload();
            payload.setUserId(UUID.fromString(raw.sub));
            payload.setJti(raw.jti);
            payload.setIat(raw.iat);
            payload.setExp(raw.exp);
            payload.setDid(raw.did);
            return payload;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse token payload JSON", e);
        }
    }

    // Inner class to map JSON keys directly
    private static class TokenPayloadRaw {
        public String sub;
        public String jti;
        public long iat;
        public long exp;
        public String did;
    }
}
