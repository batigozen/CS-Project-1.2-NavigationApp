package net.group6.transitor.backend.logic;

import net.group6.transitor.backend.api.RateLimiter;
import net.group6.transitor.utils.Config;

/**
 * RateLimitController
 * 
 * The RateLimitController class is used to manage the {@link RateLimiter}
 * object
 * This class implements the Singleton pattern using double-checked locking.
 * See {@link RateLimitController#getRateLimiter()} for details on the
 * singleton instance.
 *
 * @see <a href="https://refactoring.guru/design-patterns/singleton">Singleton
 *      Pattern on refactoring.guru</a>
 */
public class RateLimitController {
    private static RateLimiter rateLimiter;

    public static RateLimiter getRateLimiter() {
        Config config = ConfigController.getConfig();
        if (rateLimiter == null) {
            synchronized (RateLimitController.class) {
                if (rateLimiter == null) {
                    rateLimiter = new RateLimiter(config.rateLimit.dailyCapacity, config.rateLimit.hourlyCapacity,
                            config.rateLimit.minuteCapacity, config.rateLimit.fiveSecondCapacity);
                }
            }
        }
        return rateLimiter;
    }
}