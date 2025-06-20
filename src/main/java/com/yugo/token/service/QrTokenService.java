package com.yugo.token.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;



import com.yugo.token.util.TokenGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.io.InputStream;
import java.security.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class QrTokenService {

    private final CryptoService cryptoService;
    private final ObjectMapper objectMapper;

    // Loaded once on startup
    private PrivateKey privateKey;



//    @PostConstruct
//    public void init() {
//        try {
//            // Load PEM file from resources (dev mode)
//            ClassPathResource resource = new ClassPathResource("ecdsa-private.pem");
//            try (InputStream is = resource.getInputStream()) {
//                byte[] pemBytes = is.readAllBytes();
//                String pemString = new String(pemBytes, StandardCharsets.UTF_8);
//                this.privateKey = (PrivateKey) cryptoService.fromPemFormat(pemString, false);
//                log.info("Loaded ECDSA private key for QR token generation");
//            }
//        } catch (Exception e) {
//            log.error("Failed to load private key PEM", e);
//            throw new RuntimeException(e);
//        }
//
//        // Register BouncyCastle provider if not present (for SHA256withECDSA)
//        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
//            Security.addProvider(new BouncyCastleProvider());
//        }
//    }
//
//    public String generateQrToken(UUID userId) {
//        try {
//            long issuedAt = System.currentTimeMillis() / 1000;
//            long ttlSeconds = 30;
//            long expiresAt = issuedAt + ttlSeconds;
//            String nonce = UUID.randomUUID().toString();
//
//            String purpose = "TEST_PURPOSE"; // Replace with actual purpose if needed
//
//            Map<String, Object> headerMap = Map.of("alg", "ES256", "typ", "QR");
//            String header = Base64.getUrlEncoder().withoutPadding()
//                    .encodeToString(objectMapper.writeValueAsBytes(headerMap));
//
//            Map<String, Object> payloadMap = Map.of(
//                    "uid", userId.toString(),
//                    "purpose", purpose,
//                    "exp", expiresAt,
//                    "iat", issuedAt,
//                    "nonce", nonce
//            );
//
//            String payload = Base64.getUrlEncoder().withoutPadding()
//                    .encodeToString(objectMapper.writeValueAsBytes(payloadMap));
//
//            String signingInput = header + "." + payload;
//
//            Signature signature = Signature.getInstance("SHA256withECDSA", "BC");
//            signature.initSign(privateKey);
//            signature.update(signingInput.getBytes(StandardCharsets.UTF_8));
//
//            byte[] derSignature = signature.sign();
//
//            // Convert DER to raw (r+s) 64 bytes signature
//            byte[] rawSignature = TokenGenerator.convertDERToConcat(derSignature);
//
//            String signaturePart = Base64.getUrlEncoder().withoutPadding().encodeToString(rawSignature);
//
//            return signingInput + "." + signaturePart;
//
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to generate QR token", e);
//        }
//    }
}
