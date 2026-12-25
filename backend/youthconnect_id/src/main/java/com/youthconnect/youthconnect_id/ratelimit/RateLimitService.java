package com.youthconnect.youthconnect_id.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service to manage rate limiting using Bucket4j
 */
@Service
public class RateLimitService {
    
    private static final int CLEANUP_SIZE = 10_000;

    private final Map<String, Entry> cache = new ConcurrentHashMap<>();

    private record Entry(Bucket bucket, RateLimitType type) {
        /** Nothing was used, so a new bucket would be the same. */
        boolean isFull() {
            return bucket.getAvailableTokens() >= type.getRequests();
        }
    }
    
    /**
     * Resolve a bucket for the given key and rate limit type
     * 
     * @param key Unique identifier (IP address or user ID)
     * @param type Rate limit type
     * @return Bucket for rate limiting
     */
    public Bucket resolveBucket(String key, RateLimitType type) {
        // Forget old callers so the list cannot grow forever
        if (cache.size() >= CLEANUP_SIZE) {
            cache.values().removeIf(Entry::isFull);
        }
        return cache.computeIfAbsent(key, k -> new Entry(createNewBucket(type), type)).bucket();
    }
    
    /**
     * Create a new bucket with the specified rate limit configuration
     * 
     * @param type Rate limit type
     * @return New bucket instance
     */
    private Bucket createNewBucket(RateLimitType type) {
        Bandwidth limit = Bandwidth.classic(
            type.getRequests(),
            Refill.intervally(type.getRequests(), Duration.ofSeconds(type.getDurationSeconds()))
        );
        return Bucket.builder()
            .addLimit(limit)
            .build();
    }
    
    /**
     * Check if a request is allowed for the given key and type
     * 
     * @param key Unique identifier
     * @param type Rate limit type
     * @return true if request is allowed, false otherwise
     */
    public boolean tryConsume(String key, RateLimitType type) {
        Bucket bucket = resolveBucket(key, type);
        return bucket.tryConsume(1);
    }
    
    /**
     * Get the number of available tokens for the given key and type
     * 
     * @param key Unique identifier
     * @param type Rate limit type
     * @return Number of available tokens
     */
    public long getAvailableTokens(String key, RateLimitType type) {
        Bucket bucket = resolveBucket(key, type);
        return bucket.getAvailableTokens();
    }

    /**
     * Forget the requests made with the given key
     */
    public void reset(String key) {
        cache.remove(key);
    }

    /**
     * Key for something that is limited per account
     */
    public static String accountKey(String action, String portal, String email) {
        return action + ":" + portal + ":" + (email == null ? "" : email.trim().toLowerCase(Locale.ROOT));
    }
}
