package com.yugo.token.util;

import com.yugo.token.model.TapDevice;
import com.yugo.token.service.DeviceKeyStoreService;
import lombok.RequiredArgsConstructor;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Component;

import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TokenGenerator {
    static {
        Security.addProvider(new BouncyCastleProvider());
    }
    private final DeviceKeyStoreService deviceKeyStoreService;

    public String generateToken(TapDevice device, UUID userId, long validityInSeconds) throws Exception {
        // 1. Prepare token components
        String tokenId = UUID.randomUUID().toString();
        long issuedAt = System.currentTimeMillis() / 1000;
        long expiresAt = issuedAt + validityInSeconds;

        // 2. Create signing input
        String header = Base64.getUrlEncoder().withoutPadding().encodeToString(
                ("{\"alg\":\"ES256\",\"typ\":\"JWT\"}").getBytes()
        );

        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                String.format("{\"sub\":\"%s\",\"jti\":\"%s\",\"iat\":%d,\"exp\":%d,\"did\":\"%s\"}",
                        userId.toString(),
                        tokenId,
                        issuedAt,
                        expiresAt,
                        device.getDeviceId()
                ).getBytes()
        );

        String signingInput = header + "." + payload;

        // 3. Load private key (in real implementation, fetch from secure storage)
        PrivateKey privateKey = deviceKeyStoreService.getPrivateKey(device.getDeviceId());

        // 4. Generate actual signature
        Signature signature = Signature.getInstance("SHA256withECDSA", "BC");
        signature.initSign(privateKey);
        signature.update(signingInput.getBytes());
        byte[] signatureBytes = signature.sign();

        String signaturePart = Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);

        return signingInput + "." + signaturePart;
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