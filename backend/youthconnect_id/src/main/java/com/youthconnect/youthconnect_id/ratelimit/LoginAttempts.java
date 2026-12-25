package com.youthconnect.youthconnect_id.ratelimit;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Stops password guessing on one account, no matter how many addresses the guesses come from.
 */
@Component
public class LoginAttempts {

    public static final String BLOCKED_MESSAGE = "Too many failed login attempts. Please try again in 15 minutes.";

    @Autowired
    private RateLimitService rateLimitService;

    /** Counts an attempt. Returns false when the account had too many failed ones. */
    public boolean start(String portal, String email) {
        return rateLimitService.tryConsume(key(portal, email), RateLimitType.FAILED_LOGIN);
    }

    public void succeeded(String portal, String email) {
        rateLimitService.reset(key(portal, email));
    }

    private String key(String portal, String email) {
        return "login:" + portal + ":" + (email == null ? "" : email.trim().toLowerCase(Locale.ROOT));
    }
}
