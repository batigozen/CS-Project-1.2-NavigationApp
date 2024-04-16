package net.group6.transitor.backend.api;

import net.group6.transitor.utils.Config;

/**
 * RateLimitManager
 * 
 * The RateLimitManager class is used to manage the rate limiter object
 * 
 * @attribute rateLimiter The rate limiter object
 */
public class RateLimitManager {
    private static RateLimiter rateLimiter;

    public static RateLimiter getRateLimiter(Config config) {
        if (rateLimiter == null) {
            synchronized (RateLimitManager.class) {
                if (rateLimiter == null) {
                    rateLimiter = new RateLimiter(config.rateLimit.dailyCapacity, config.rateLimit.hourlyCapacity,
                            config.rateLimit.minuteCapacity, config.rateLimit.fiveSecondCapacity);
                }
            }
        }
        return rateLimiter;
    }
}