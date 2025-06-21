package com.yugo.token.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class QrTokenPayload {
    private UUID uid;
    private String purpose;
    private long iat;
    private long exp;
    private String nonce;

    public static QrTokenPayload fromJson(String json) {
        try {
            return new ObjectMapper().readValue(json, QrTokenPayload.class);
        } catch (Exception e) {
            throw new RuntimeException("Invalid QR payload", e);
        }
    }

    public void validate() {
        long now = Instant.now().getEpochSecond();
        if (exp < now) throw new IllegalArgumentException("QR token expired");
        if (iat > now) throw new IllegalArgumentException("QR token iat is in future");
        if (uid == null || nonce == null) throw new IllegalArgumentException("Missing uid or nonce");
    }
}
