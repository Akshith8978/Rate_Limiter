package com.springboot.ratelimiter.user.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.test.util.ReflectionTestUtils;

import java.net.Socket;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class RateLimiterRedisIntegrationTest {

    private LettuceConnectionFactory connectionFactory;
    private RedisTemplate<String, Object> redisTemplate;
    private RateLimiterServiceImpl rateLimiterService;
    private String testClientKey;

    @BeforeEach
    void setUp() {
        String host = System.getenv().getOrDefault("REDIS_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("REDIS_PORT", "6379"));

        assumeTrue(isRedisReachable(host, port), "Redis is not reachable at " + host + ":" + port);

        connectionFactory = new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port));
        connectionFactory.afterPropertiesSet();

        redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        redisTemplate.afterPropertiesSet();

        rateLimiterService = new RateLimiterServiceImpl(redisTemplate);
        ReflectionTestUtils.setField(rateLimiterService, "MAX_REQUESTS", 3);
        ReflectionTestUtils.setField(rateLimiterService, "TIME_WINDOW_IN_SECONDS", 60);

        testClientKey = "test:" + UUID.randomUUID();
    }

    @AfterEach
    void tearDown() {
        if (redisTemplate != null && testClientKey != null) {
            redisTemplate.delete("rate_limiter:" + testClientKey);
        }
        if (connectionFactory != null) {
            connectionFactory.destroy();
        }
    }

    @Test
    void luaScriptEnforcesAtomicPerClientLimitOnRealRedis() {
        assertTrue(rateLimiterService.isAllowed(testClientKey));
        assertTrue(rateLimiterService.isAllowed(testClientKey));
        assertTrue(rateLimiterService.isAllowed(testClientKey));
        assertFalse(rateLimiterService.isAllowed(testClientKey));
    }

    private boolean isRedisReachable(String host, int port) {
        try (Socket socket = new Socket(host, port)) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
