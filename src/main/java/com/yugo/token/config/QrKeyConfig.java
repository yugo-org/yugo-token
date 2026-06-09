package com.yugo.token.config;

import com.yugo.token.service.CryptoService;
import com.yugo.token.service.KeyStoreService;
import com.yugo.token.util.QrCryptoUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;
import java.security.PrivateKey;
import java.security.PublicKey;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class QrKeyConfig {

    private final KeyStoreService keyStoreService;
    private final CryptoService cryptoService;

    @Value("${qr.keys.private:classpath:keys/qr/qr-private.pem}")
    private String privateKeyLocation;

    @Value("${qr.keys.public:classpath:keys/qr/qr-public.pem}")
    private String publicKeyLocation;

    @Bean
    public PrivateKey qrPrivateKey() throws Exception {
        try {
            String pem = keyStoreService.getQrPrivateKeyPem();
            log.info("Loaded QR private key from Vault");
            return (PrivateKey) cryptoService.fromPemFormat(pem, false);
        } catch (RuntimeException ex) {
            log.warn("Falling back to file-based QR private key: {}", ex.getMessage());
            try (InputStream is = loadKey(privateKeyLocation)) {
                return QrCryptoUtils.readPrivateKey(is);
            }
        }
    }

    @Bean
    public PublicKey qrPublicKey() throws Exception {
        try {
            String pem = keyStoreService.getQrPublicKeyPem();
            log.info("Loaded QR public key from Vault");
            return (PublicKey) cryptoService.fromPemFormat(pem, true);
        } catch (RuntimeException ex) {
            log.warn("Falling back to file-based QR public key: {}", ex.getMessage());
            try (InputStream is = loadKey(publicKeyLocation)) {
                return QrCryptoUtils.readPublicKey(is);
            }
        }
    }

    private InputStream loadKey(String location) throws Exception {
        var ctx = new org.springframework.core.io.DefaultResourceLoader();
        return ctx.getResource(location).getInputStream();
    }
}
