package com.yugo.token.config;

import com.yugo.token.util.QrCryptoUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;
import java.security.PrivateKey;
import java.security.PublicKey;

@Configuration
public class QrKeyConfig {

    @Value("${qr.keys.private:classpath:keys/qr/qr-private.pem}")
    private String privateKeyLocation;

    @Value("${qr.keys.public:classpath:keys/qr/qr-public.pem}")
    private String publicKeyLocation;

    @Bean
    public PrivateKey qrPrivateKey() throws Exception {
        try (InputStream is = loadKey(privateKeyLocation)) {
            return QrCryptoUtils.readPrivateKey(is);
        }
    }

    @Bean
    public PublicKey qrPublicKey() throws Exception {
        try (InputStream is = loadKey(publicKeyLocation)) {
            return QrCryptoUtils.readPublicKey(is);
        }
    }

    private InputStream loadKey(String location) throws Exception {
        var ctx = new org.springframework.core.io.DefaultResourceLoader();
        return ctx.getResource(location).getInputStream();
    }
}
