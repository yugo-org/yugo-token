package com.yugo.token.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.security.PrivateKey;

@Service
@RequiredArgsConstructor
public class KeyStoreService {

    private final StringRedisTemplate redisTemplate;
    private final CryptoService cryptoService;

    private static final String KEY_PREFIX = "device:privateKey:";

    public void storePrivateKey(String deviceId, String privateKeyPem) {
        String redisKey = KEY_PREFIX + deviceId;
        redisTemplate.opsForValue().set(redisKey, privateKeyPem);
    }

    public PrivateKey getPrivateKey(String deviceId) {
        String stringKey = redisTemplate.opsForValue().get(KEY_PREFIX + deviceId);
        Key key = cryptoService.fromPemFormat(stringKey, false);
        return (PrivateKey) cryptoService.fromPemFormat((cryptoService.toPemFormat(key, false)),false);
    }

    public void deletePrivateKey(String deviceId) {
        redisTemplate.delete(KEY_PREFIX + deviceId);
    }

    public boolean hasPrivateKey(String deviceId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(KEY_PREFIX + deviceId));
    }

    protected PrivateKey getCentralPrivateKey() {
        String globalKeyPem = redisTemplate.opsForValue().get("global:privateKey");
        if (globalKeyPem == null) {
            throw new IllegalStateException("Global private key not found in Redis");
        }
        Key key = cryptoService.fromPemFormat(globalKeyPem, false);
        return (PrivateKey) cryptoService.fromPemFormat((cryptoService.toPemFormat(key, false)),false);}
}
