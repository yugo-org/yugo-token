package com.yugo.token.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yugo.token.exception.TokenGenerationException;
import com.yugo.token.model.TapDevice;
import com.yugo.token.service.DeviceKeyStoreService;
import lombok.RequiredArgsConstructor;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TokenGenerator {
    static {
        Security.addProvider(new BouncyCastleProvider());
    }
    private final DeviceKeyStoreService deviceKeyStoreService;
    private final ObjectMapper objectMapper;


    public String generateToken(TapDevice device, UUID userId, long validityInSeconds, String nonce) throws Exception {
        try{
            // 1. Prepare token components
            String tokenId = UUID.randomUUID().toString();
            long issuedAt = System.currentTimeMillis() / 1000;
            long expiresAt = issuedAt + validityInSeconds;

            // 2. Create signing input
            Map<String, Object> headerMap = Map.of("alg", "ES256", "typ", "JWT");
            String header = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    objectMapper.writeValueAsBytes(headerMap)
            );


            Map<String, Object> payloadMap = Map.of(
                    "sub", userId.toString(),
                    "jti", tokenId,
                    "iat", issuedAt,
                    "exp", expiresAt,
                    "did", device.getDeviceId(),
                    "nonce", nonce
            );

            String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    objectMapper.writeValueAsBytes(payloadMap)
            );


            String signingInput = header + "." + payload;

            // 3. Load private key (in real implementation, fetch from secure storage)
            PrivateKey privateKey = deviceKeyStoreService.getPrivateKey(device.getDeviceId());

            // 4. Generate actual signature
            Signature signature = Signature.getInstance("SHA256withECDSA", "BC");
            signature.initSign(privateKey);
            signature.update(signingInput.getBytes(StandardCharsets.UTF_8));
            byte[] signatureBytes = signature.sign();

            String signaturePart = Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);

            return signingInput + "." + signaturePart;
        }catch (Exception e){
            throw new TokenGenerationException("Failed to generate token for: " + device.getDeviceId());
        }
    }

    private PrivateKey loadPrivateKey(String privateKeyPem) throws Exception {
        String privateKeyBase64 = privateKeyPem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(privateKeyBase64);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
        KeyFactory keyFactory = KeyFactory.getInstance("EC");
        return keyFactory.generatePrivate(keySpec);
    }
}