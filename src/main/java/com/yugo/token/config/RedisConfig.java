package com.yugo.token.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericToStringSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, String> redisTemplate = new RedisTemplate<>();

        redisTemplate.setConnectionFactory(redisConnectionFactory);
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(new GenericToStringSerializer<>(String.class));
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        redisTemplate.setHashValueSerializer(new GenericToStringSerializer<>(String.class));
        return redisTemplate;

    }

    @Bean
    public RedisTemplate<String, Boolean> bloomFilterRedisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Boolean> bloomFilterRedisTemplate = new RedisTemplate<>();

        bloomFilterRedisTemplate.setConnectionFactory(redisConnectionFactory);
        bloomFilterRedisTemplate.setKeySerializer(new StringRedisSerializer());
        bloomFilterRedisTemplate.setValueSerializer(new GenericToStringSerializer<>(Boolean.class));
        bloomFilterRedisTemplate.afterPropertiesSet();
        return bloomFilterRedisTemplate;
    }
}
