package com.yugo.token.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultOperations;
import org.springframework.vault.core.VaultKeyValueOperations;
import org.springframework.vault.core.VaultKeyValueOperationsSupport;

import java.security.Key;
import java.security.PrivateKey;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KeyStoreService {

    private final CryptoService cryptoService;
    private final ObjectProvider<VaultOperations> vaultOperationsProvider;

    private static final String VAULT_PATH_PREFIX = "device/privateKey/";
    private static final String VAULT_GLOBAL_KEY = "global/privateKey";
    private static final String VAULT_QR_PRIVATE_KEY = "qr/privateKey";
    private static final String VAULT_QR_PUBLIC_KEY = "qr/publicKey";

    private VaultKeyValueOperations kvOps() {
        VaultOperations vaultOperations = vaultOperationsProvider.getIfAvailable();
        if (vaultOperations == null) {
            throw new IllegalStateException("Vault is disabled or not configured for yugo-token");
        }
        return vaultOperations.opsForKeyValue("secret", VaultKeyValueOperationsSupport.KeyValueBackend.KV_2);
    }


    public String getQrPrivateKeyPem() {
        return getRequiredPem(VAULT_QR_PRIVATE_KEY, "QR private key");
    }

    public String getQrPublicKeyPem() {
        return getRequiredPem(VAULT_QR_PUBLIC_KEY, "QR public key");
    }

    public boolean hasQrKeyPair() {
        return hasSecretKey(VAULT_QR_PRIVATE_KEY) && hasSecretKey(VAULT_QR_PUBLIC_KEY);
    }

    private boolean hasSecretKey(String path) {
        var secret = kvOps().get(path);
        Map<String, Object> data = (secret != null) ? secret.getData() : null;
        return data != null && data.containsKey("key");
    }

    private String getRequiredPem(String path, String label) {
        var secret = kvOps().get(path);
        Map<String, Object> data = (secret != null) ? secret.getData() : null;

        if (data == null || !data.containsKey("key")) {
            throw new IllegalStateException(label + " not found in Vault");
        }

        return (String) data.get("key");
    }

    public void storePrivateKey(String deviceId, String privateKeyPem) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Device ID cannot be null or blank");
        }
        if (privateKeyPem == null || privateKeyPem.isBlank()) {
            throw new IllegalArgumentException("Private Key PEM cannot be null or blank");
        }
        kvOps().put(VAULT_PATH_PREFIX + deviceId, Map.of("key", privateKeyPem));
    }

    public PrivateKey getPrivateKey(String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Device ID cannot be null or blank");
        }
        var secret = kvOps().get(VAULT_PATH_PREFIX + deviceId);
        Map<String, Object> data = (secret != null) ? secret.getData() : null;

        if (data == null || !data.containsKey("key")) {
            throw new IllegalStateException("Private key not found in Vault for device: " + deviceId);
        }

        String pem = (String) data.get("key");
        Key key = cryptoService.fromPemFormat(pem, false);
        return (PrivateKey) cryptoService.fromPemFormat(cryptoService.toPemFormat(key, false), false);
    }

    public void deletePrivateKey(String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Device ID cannot be null or blank");
        }
        kvOps().delete(VAULT_PATH_PREFIX + deviceId);
    }

    public boolean hasPrivateKey(String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            return false;
        }
        var secret = kvOps().get(VAULT_PATH_PREFIX + deviceId);
        Map<String, Object> data = (secret != null) ? secret.getData() : null;
        return data != null && data.containsKey("key");
    }

    protected PrivateKey getCentralPrivateKey() {
        var secret = kvOps().get(VAULT_GLOBAL_KEY);
        Map<String, Object> data = (secret != null) ? secret.getData() : null;

        if (data == null || !data.containsKey("key")) {
            throw new IllegalStateException("Global private key not found in Vault");
        }

        String pem = (String) data.get("key");
        Key key = cryptoService.fromPemFormat(pem, false);
        return (PrivateKey) cryptoService.fromPemFormat(cryptoService.toPemFormat(key, false), false);
    }
}
