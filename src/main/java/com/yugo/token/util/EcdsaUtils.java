package com.yugo.token.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class EcdsaUtils {

    private final RedisTemplate<String, String> redisTemplate;

    private static final String DEV_PRIVATE_KEY_REDIS_KEY = "ecdsa:qr:dev:private_key";

    public String signJwt(Map<String, Object> payload) {
        try {
            String privateKeyPem = redisTemplate.opsForValue().get(DEV_PRIVATE_KEY_REDIS_KEY);
            if (privateKeyPem == null) throw new IllegalStateException("Private key not found in Redis");

            PrivateKey privateKey = parsePrivateKeyFromPem(privateKeyPem);

            String header = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString("{\"alg\":\"ES256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

            String payloadJson = new ObjectMapper().writeValueAsString(payload);
            String payloadEncoded = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));

            String signingInput = header + "." + payloadEncoded;

            Signature signature = Signature.getInstance("SHA256withECDSA");
            signature.initSign(privateKey);
            signature.update(signingInput.getBytes(StandardCharsets.UTF_8));
            byte[] signatureBytes = signature.sign();
            String signatureEncoded = Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);

            return signingInput + "." + signatureEncoded;
        } catch (Exception e) {
            throw new RuntimeException("JWT signing failed "+ e.getMessage(), e);
        }
    }

    private PrivateKey parsePrivateKeyFromPem(String pem) throws Exception {
        String cleanPem = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        byte[] keyBytes = Base64.getDecoder().decode(cleanPem);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("EC");
        return kf.generatePrivate(spec);
    }
}
