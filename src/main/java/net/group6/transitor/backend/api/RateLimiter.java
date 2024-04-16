package net.group6.transitor.backend.api;

import java.util.concurrent.atomic.AtomicLong;

import net.group6.transitor.utils.Logger;

/* RateLimiter
 * 
 * A class that limits the number of requests that can be made to the API
 * 
 * @attribute dailyCapacity The maximum number of requests that can be made in a day
 * @attribute hourlyCapacity The maximum number of requests that can be made in an hour
 * @attribute minuteCapacity The maximum number of requests that can be made in a minute
 * @attribute fiveSecondCapacity The maximum number of requests that can be made in five seconds
 * 
 * @attribute dailyTokens The number of requests that can be made in a day
 * @attribute hourlyTokens The number of requests that can be made in an hour
 * @attribute minuteTokens The number of requests that can be made in a minute
 * @attribute fiveSecondTokens The number of requests that can be made in five seconds
 * 
 * @attribute lastSecondRefillTimestamp The timestamp of the last refill of the fiveSecondTokens
 * @attribute lastMinuteRefillTimestamp The timestamp of the last refill of the minuteTokens
 * @attribute lastHourlyRefillTimestamp The timestamp of the last refill of the hourlyTokens
 * @attribute lastDailyRefillTimestamp The timestamp of the last refill of the dailyTokens
*/
public class RateLimiter {
    private final long dailyCapacity;
    private final long hourlyCapacity;
    private final long minuteCapacity;
    private final long fiveSecondCapacity;

    private AtomicLong dailyTokens;
    private AtomicLong hourlyTokens;
    private AtomicLong minuteTokens;
    private AtomicLong fiveSecondTokens;

    private long lastSecondRefillTimestamp;
    private long lastMinuteRefillTimestamp;
    private long lastHourlyRefillTimestamp;
    private long lastDailyRefillTimestamp;

    /**
     * creates new instance of rate limiter
     * 
     * @param dailyCapacity      max available tokens per day
     * @param hourlyCapacity     max available tokens per hour
     * @param minuteCapacity     max available tokens per minute
     * @param fiveSecondCapacity max available tokens per five seconds
     */
    public RateLimiter(long dailyCapacity, long hourlyCapacity, long minuteCapacity, long fiveSecondCapacity) {
        this.dailyCapacity = dailyCapacity;
        this.hourlyCapacity = hourlyCapacity;
        this.minuteCapacity = minuteCapacity;
        this.fiveSecondCapacity = fiveSecondCapacity;

        dailyTokens = new AtomicLong(dailyCapacity);
        hourlyTokens = new AtomicLong(hourlyCapacity);
        minuteTokens = new AtomicLong(minuteCapacity);
        fiveSecondTokens = new AtomicLong(fiveSecondCapacity);

        this.lastDailyRefillTimestamp = System.currentTimeMillis();
        this.lastHourlyRefillTimestamp = System.currentTimeMillis();
        this.lastMinuteRefillTimestamp = System.currentTimeMillis();
        this.lastSecondRefillTimestamp = System.currentTimeMillis();
    }

    /**
     * check if there are enough tokens available
     * 
     * @return true if there are enough tokens
     */
    public synchronized boolean allowRequest() {
        refill();
        if (fiveSecondTokens.get() > 0 && minuteTokens.get() > 0 && hourlyTokens.get() > 0 && dailyTokens.get() > 0) {
            fiveSecondTokens.decrementAndGet();
            minuteTokens.decrementAndGet();
            hourlyTokens.decrementAndGet();
            dailyTokens.decrementAndGet();
            return true;
        }
        return false;
    }

    /**
     * refills tokens
     */
    private void refill() {
        refillSecondCapacity();
        refillminuteCapacity();
        refillHourlyCapacity();
        refillDailyCapacity();
    }

    /**
     * refills tokens after five seconds
     */
    private void refillSecondCapacity() {
        long now = System.currentTimeMillis();
        long elapsedTime = elapsedTimeCalculator(now, lastSecondRefillTimestamp);
        long secondsPassed = elapsedTime / 1000;
        if (secondsPassed >= 5 && fiveSecondTokens.get() < fiveSecondCapacity) {
            fiveSecondTokens.incrementAndGet();
            lastSecondRefillTimestamp = System.currentTimeMillis();
        }
    }

    /**
     * refills tokens after a minute
     */
    private void refillminuteCapacity() {
        long now = System.currentTimeMillis();
        long elapsedTime = elapsedTimeCalculator(now, lastMinuteRefillTimestamp);
        long minutesPassed = elapsedTime / 1000 / 60;
        Logger.info("Minutes passed: " + minutesPassed);
        if (minutesPassed >= 1 && minuteTokens.get() < minuteCapacity) {
            minuteTokens.set(this.minuteCapacity);
            lastMinuteRefillTimestamp = System.currentTimeMillis();
        }
    }

    /**
     * refills tokens after an hour
     */
    private void refillHourlyCapacity() {
        long now = System.currentTimeMillis();
        long elapsedTime = elapsedTimeCalculator(now, lastHourlyRefillTimestamp);
        long hoursPassed = elapsedTime / 1000 / 60 / 60;
        if (hoursPassed >= 1 && hourlyTokens.get() < hourlyCapacity) {
            hourlyTokens.set(40);
            lastHourlyRefillTimestamp = System.currentTimeMillis();
        }
    }

    /**
     * refills tokens after a day
     */
    private void refillDailyCapacity() {
        long now = System.currentTimeMillis();
        long elapsedTime = elapsedTimeCalculator(now, lastDailyRefillTimestamp);
        long daysPassed = elapsedTime / 1000 / 60 / 60 / 24;
        if ((daysPassed) >= 1 && dailyTokens.get() < dailyCapacity) {
            dailyTokens.set(this.dailyCapacity);
            lastDailyRefillTimestamp = System.currentTimeMillis();
        }
    }

    /**
     * calculates elapsed time
     * 
     * @param now             current time stamp
     * @param refillTimestamp time stamp of last refill
     * @return elapsed time betweem mow and last refill
     */
    private long elapsedTimeCalculator(long now, long refillTimestamp) {
        long elapsedTime = now - refillTimestamp;
        return elapsedTime;
    }
}
