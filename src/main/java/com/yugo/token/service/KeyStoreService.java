package com.yugo.token.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultResponse;

import java.security.Key;
import java.security.PrivateKey;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KeyStoreService {

    private final CryptoService cryptoService;

    @Autowired
    private final VaultTemplate vaultTemplate;

    private static final String VAULT_PATH_PREFIX = "secret/device/privateKey/";
    private static final String VAULT_GLOBAL_KEY = "secret/global/privateKey";
    public void storePrivateKey(String deviceId, String privateKeyPem) {
        vaultTemplate.write(VAULT_PATH_PREFIX + deviceId, Map.of("key", privateKeyPem));
    }

    public PrivateKey getPrivateKey(String deviceId) {
        VaultResponse vaultResponse = vaultTemplate.read(VAULT_PATH_PREFIX + deviceId);
        if (vaultResponse == null || vaultResponse.getData() == null) {
            throw new IllegalStateException("Private key not found in Vault for device: " + deviceId);
        }
        String privateKeyPem = (String) vaultResponse.getData().get("key");
        Key privateKey = cryptoService.fromPemFormat(privateKeyPem, false);
        return (PrivateKey)  cryptoService.fromPemFormat(cryptoService.toPemFormat(privateKey,false), false);

    }

    public void deletePrivateKey(String deviceId) {
        vaultTemplate.delete(VAULT_PATH_PREFIX + deviceId);

    }

    public boolean hasPrivateKey(String deviceId) {
        VaultResponse response = vaultTemplate.read(VAULT_PATH_PREFIX + deviceId);
        return response != null && response.getData() != null && response.getData().containsKey("key");
    }

    protected PrivateKey getCentralPrivateKey() {
        VaultResponse response = vaultTemplate.read(VAULT_GLOBAL_KEY);
        if(response ==null || response.getData() == null ) {
            throw new IllegalStateException("Global private key not found in Vault");
        }

            String globalKeyPem = (String) response.getData().get("key");
            Key key = cryptoService.fromPemFormat(globalKeyPem, false);
            return (PrivateKey) cryptoService.fromPemFormat(cryptoService.toPemFormat(key, false), false);

    }
}
