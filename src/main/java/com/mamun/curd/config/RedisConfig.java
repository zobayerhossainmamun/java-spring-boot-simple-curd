package com.mamun.curd.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    @Primary
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        try {
            connectionFactory.getConnection().ping();

            RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                    .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                    .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                    .entryTtl(Duration.ofMinutes(5));

            Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

            cacheConfigurations.put("posts", defaultConfig.entryTtl(Duration.ofMinutes(10)));
            cacheConfigurations.put("post", defaultConfig.entryTtl(Duration.ofMinutes(5)));
            cacheConfigurations.put("users", defaultConfig.entryTtl(Duration.ofMinutes(30)));
            cacheConfigurations.put("user", defaultConfig.entryTtl(Duration.ofMinutes(15)));
            cacheConfigurations.put("likes", defaultConfig.entryTtl(Duration.ofMinutes(2)));
            cacheConfigurations.put("follows", defaultConfig.entryTtl(Duration.ofMinutes(5)));
            cacheConfigurations.put("likeCounts", defaultConfig.entryTtl(Duration.ofMinutes(1)));
            cacheConfigurations.put("followingUsers", defaultConfig.entryTtl(Duration.ofMinutes(5)));
            cacheConfigurations.put("recommendedUsers", defaultConfig.entryTtl(Duration.ofMinutes(10)));

            return RedisCacheManager.builder(connectionFactory)
                    .cacheDefaults(defaultConfig)
                    .withInitialCacheConfigurations(cacheConfigurations)
                    .build();
        } catch (Exception e) {
            System.out.println("Redis连接失败，使用本地缓存: " + e.getMessage());
            return new ConcurrentMapCacheManager(
                    "posts", "post", "users", "user", "likes", "follows",
                    "likeCounts", "followingUsers", "recommendedUsers"
            );
        }
    }
}
