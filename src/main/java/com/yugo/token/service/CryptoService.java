package com.yugo.token.service;

import com.yugo.token.util.TokenGenerator;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jce.ECNamedCurveTable;
import org.bouncycastle.jce.spec.ECNamedCurveParameterSpec;
import org.bouncycastle.jce.spec.ECPublicKeySpec;
import org.bouncycastle.math.ec.ECPoint;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import static com.yugo.token.util.TokenGenerator.convertConcatToDER;

@Service
@Slf4j
public class CryptoService {

    /**
     * Generates an EC (ECDSA) key pair for the given curve name.
     * Defaults to P-256 (secp256r1) if no curveName is provided.
     */
    // Note: This method uses BouncyCastle for named curves other than P-256.
    //Testing only: on production key geenration is done by the device itself.
    public KeyPair generateEcdsaKeyPair(String curveName) {
        try {
            String curve = (curveName == null || curveName.isEmpty()) ? "secp256r1" : curveName;
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
            if ("secp256r1".equalsIgnoreCase(curve) || "P-256".equalsIgnoreCase(curve)) {
                keyGen.initialize(256);
            } else {
                // For other named curves, use BouncyCastle if needed (add provider)
                ECNamedCurveParameterSpec spec = ECNamedCurveTable.getParameterSpec(curve);
                if (spec == null) {
                    throw new IllegalArgumentException("Unsupported curve: " + curve);
                }
                keyGen.initialize(spec.getN().bitLength());
            }
            return keyGen.generateKeyPair();
        } catch (Exception e) {
            log.error("Failed to generate EC key pair", e);
            throw new RuntimeException("Key pair generation failed", e);
        }
    }

    /**
     * Verifies ECDSA signature given payload, base64-url encoded signature,
     * PEM-formatted public key, and curve name.
     */
    public boolean verifyECDSASignature(String payload, String signature, String publicKeyPem, String curveName) {
        try {
            String publicKeyBase64 = publicKeyPem
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyBase64);
            byte[] signatureBytes = Base64.getUrlDecoder().decode(signature);

            PublicKey publicKey;
            if (curveName.startsWith("P-")) {
                KeyFactory kf = KeyFactory.getInstance("EC");
                publicKey = kf.generatePublic(new X509EncodedKeySpec(publicKeyBytes));
            } else {
                ECNamedCurveParameterSpec spec = ECNamedCurveTable.getParameterSpec(curveName);
                KeyFactory kf = KeyFactory.getInstance("EC", "BC");
                ECPoint point = spec.getCurve().decodePoint(publicKeyBytes);
                publicKey = kf.generatePublic(new ECPublicKeySpec(point, spec));
            }

            Signature ecdsaVerify = Signature.getInstance("SHA256withECDSA");
            ecdsaVerify.initVerify(publicKey);
            ecdsaVerify.update(payload.getBytes(StandardCharsets.UTF_8));
            byte[] derSignature = convertConcatToDER(signatureBytes);
            return ecdsaVerify.verify(derSignature);



        } catch (Exception e) {
            log.error("ECDSA verification failed", e);
            return false;
        }
    }

    /**
     * Utility to encode a Key to PEM format string (public or private).
     */
    public String toPemFormat(Key key, boolean isPublic) {
        String type = isPublic ? "PUBLIC KEY" : "PRIVATE KEY";
        String base64 = Base64.getEncoder().encodeToString(key.getEncoded());
        StringBuilder pem = new StringBuilder();
        pem.append("-----BEGIN ").append(type).append("-----\n");
        for (int i = 0; i < base64.length(); i += 64) {
            int endIndex = Math.min(i + 64, base64.length());
            pem.append(base64, i, endIndex).append("\n");
        }
        pem.append("-----END ").append(type).append("-----");
        return pem.toString();
    }
    public Key fromPemFormat(String pem, boolean isPublic) {
        try {
            String base64 = pem
                    .replace("-----BEGIN " + (isPublic ? "PUBLIC" : "PRIVATE") + " KEY-----", "")
                    .replace("-----END " + (isPublic ? "PUBLIC" : "PRIVATE") + " KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] keyBytes = Base64.getDecoder().decode(base64);
            KeyFactory keyFactory = KeyFactory.getInstance("EC");
            if (isPublic) {
                return keyFactory.generatePublic(new X509EncodedKeySpec(keyBytes));
            } else {
                return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
            }
        } catch (Exception e) {
            log.error("Failed to parse PEM key", e);
            throw new RuntimeException("Invalid PEM format", e);
        }
    }


}
