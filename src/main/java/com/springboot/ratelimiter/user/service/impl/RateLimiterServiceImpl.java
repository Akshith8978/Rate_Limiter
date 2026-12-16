package com.springboot.ratelimiter.user.service.impl;

import com.springboot.ratelimiter.user.service.RateLimiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RateLimiterServiceImpl implements RateLimiterService {

    private static final DefaultRedisScript<Long> INCREMENT_SCRIPT = new DefaultRedisScript<>(
            "local current = redis.call('INCR', KEYS[1]) " +
            "if tonumber(current) == 1 then " +
            "    redis.call('EXPIRE', KEYS[1], tonumber(ARGV[1])) " +
            "end " +
            "return current",
            Long.class
    );

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${rate.limiter.max.requests}")
    private int MAX_REQUESTS;

    @Value("${rate.limiter.time.window.seconds}")
    private int TIME_WINDOW_IN_SECONDS;

    @Override
    public boolean isAllowed() {
        return isAllowed("global");
    }

    @Override
    public boolean isAllowed(String clientKey) {
        String normalizedKey = (clientKey == null || clientKey.isBlank()) ? "global" : clientKey.trim();
        String key = "rate_limiter:" + normalizedKey;
        Long count = redisTemplate.execute(INCREMENT_SCRIPT, List.of(key), TIME_WINDOW_IN_SECONDS);
        return count != null && count <= MAX_REQUESTS;
    }
}
