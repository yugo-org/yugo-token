package com.yugo.token;

public interface RedisService {
    void save(String key, String value);
    String get(String key);
}
