package com.yugo.token.util;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.*;
import java.util.Base64;

public class QrCryptoUtils {

    public static PrivateKey readPrivateKey(InputStream is) throws Exception {
        String pem = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        String base64 = pem
                .replaceAll("-----\\w+ PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(base64);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
        return KeyFactory.getInstance("EC").generatePrivate(spec);
    }

    public static PublicKey readPublicKey(InputStream is) throws Exception {
        String pem = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        String base64 = pem
                .replaceAll("-----\\w+ PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(base64);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
        return KeyFactory.getInstance("EC").generatePublic(spec);
    }

    public static byte[] signConcat(String data, PrivateKey priv) throws Exception {
        Signature sig = Signature.getInstance("SHA256withECDSA");
        sig.initSign(priv);
        sig.update(data.getBytes(StandardCharsets.UTF_8));
        return TokenGenerator.convertDERToConcat(sig.sign());
    }

    public static boolean verifyConcat(String data, byte[] sigConcat, PublicKey pub) throws Exception {
        Signature sig = Signature.getInstance("SHA256withECDSA");
        sig.initVerify(pub);
        sig.update(data.getBytes(StandardCharsets.UTF_8));
        byte[] der = TokenGenerator.convertConcatToDER(sigConcat);
        return sig.verify(der);
    }
}
