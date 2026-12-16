package com.springboot.ratelimiter.user.service;

public interface RateLimiterService {
    boolean isAllowed();
    boolean isAllowed(String clientKey);
}
