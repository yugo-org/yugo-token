package com.yugo.token.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yugo.token.exception.TokenGenerationException;
import com.yugo.token.model.TapDevice;
import com.yugo.token.service.KeyStoreService;
import lombok.RequiredArgsConstructor;
import org.bouncycastle.asn1.*;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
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
    private final KeyStoreService deviceKeyStoreService;
    private final ObjectMapper objectMapper;


    public String generateToken(TapDevice device, UUID userId, long validityInSeconds, String nonce, String source) throws Exception {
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
                    "did", device.getId(),
                    "nonce", nonce
                    ,"source", source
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


            byte[] rawSignature = convertDERToConcat(signatureBytes);
            String signaturePart = Base64.getUrlEncoder().withoutPadding().encodeToString(rawSignature);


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




    public static byte[] convertDERToConcat(byte[] derSignature) throws Exception {
        try (ASN1InputStream asn1InputStream = new ASN1InputStream(derSignature)) {
            ASN1Sequence sequence = (ASN1Sequence) asn1InputStream.readObject();
            ASN1Integer rAsn1 = (ASN1Integer) sequence.getObjectAt(0);
            ASN1Integer sAsn1 = (ASN1Integer) sequence.getObjectAt(1);

            byte[] r = ensureFixedLength(rAsn1.getValue().toByteArray(), 32);
            byte[] s = ensureFixedLength(sAsn1.getValue().toByteArray(), 32);

            byte[] concat = new byte[64];
            System.arraycopy(r, 0, concat, 0, 32);
            System.arraycopy(s, 0, concat, 32, 32);

            return concat;
        }
    }
    public static byte[] convertConcatToDER(byte[] concatSignature) throws Exception {
        if (concatSignature.length != 64) {
            throw new IllegalArgumentException("Invalid ECDSA signature length: expected 64 bytes (r + s)");
        }

        byte[] rBytes = new byte[32];
        byte[] sBytes = new byte[32];
        System.arraycopy(concatSignature, 0, rBytes, 0, 32);
        System.arraycopy(concatSignature, 32, sBytes, 0, 32);

        BigInteger r = new BigInteger(1, rBytes);
        BigInteger s = new BigInteger(1, sBytes);

        ASN1EncodableVector vector = new ASN1EncodableVector();
        vector.add(new ASN1Integer(r));
        vector.add(new ASN1Integer(s));
        DERSequence seq = new DERSequence(vector);
        return seq.getEncoded();
    }



    private static byte[] ensureFixedLength(byte[] src, int length) {
        if (src.length == length) return src;
        byte[] dst = new byte[length];
        if (src.length > length) {
            // truncate leading zero if oversized
            System.arraycopy(src, src.length - length, dst, 0, length);
        } else {
            // left pad with zeroes
            System.arraycopy(src, 0, dst, length - src.length, src.length);
        }
        return dst;
    }

}