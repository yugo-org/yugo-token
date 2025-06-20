package com.yugo.token;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;


@TestConfiguration
@Profile("test")
public class MockExternalConfig {



    @Bean
    public RedisService redisService() {
        return new RedisService() {
            @Override
            public void save(String key, String value) {
                System.out.println("Mock Redis save: " + key + " -> " + value);
            }

            @Override
            public String get(String key) {
                System.out.println("Mock Redis get: " + key);
                return "mock-value";
            }
        };
    }

}