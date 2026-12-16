package com.springboot.ratelimiter.user.service.impl;

import com.springboot.ratelimiter.base.AbstractBaseServiceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class RateLimiterServiceImplTest extends AbstractBaseServiceTest {

    @InjectMocks
    private RateLimiterServiceImpl rateLimiterService;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(rateLimiterService, "MAX_REQUESTS", 5);
        ReflectionTestUtils.setField(rateLimiterService, "TIME_WINDOW_IN_SECONDS", 60);
    }

    @Test
    public void testIsAllowed_FirstRequest() {
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of("rate_limiter:ip:1.2.3.4")), eq(60))).thenReturn(1L);
        assertTrue(rateLimiterService.isAllowed("ip:1.2.3.4"));
    }

    @Test
    public void testIsAllowed_AtLimit() {
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of("rate_limiter:ip:1.2.3.4")), eq(60))).thenReturn(5L);
        assertTrue(rateLimiterService.isAllowed("ip:1.2.3.4"));
    }

    @Test
    public void testIsAllowed_LimitExceeded() {
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of("rate_limiter:ip:1.2.3.4")), eq(60))).thenReturn(6L);
        assertFalse(rateLimiterService.isAllowed("ip:1.2.3.4"));
    }

    @Test
    public void testIsAllowed_IsolatedPerClient() {
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of("rate_limiter:ip:1.2.3.4")), eq(60))).thenReturn(6L);
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of("rate_limiter:ip:5.6.7.8")), eq(60))).thenReturn(1L);
        assertFalse(rateLimiterService.isAllowed("ip:1.2.3.4"));
        assertTrue(rateLimiterService.isAllowed("ip:5.6.7.8"));
    }
}
