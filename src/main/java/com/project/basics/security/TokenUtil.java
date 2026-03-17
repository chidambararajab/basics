package com.project.basics.security;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple UUID-based token store.
 * Tokens are stored in-memory (resets on server restart).
 * For production use, replace with JWT or a persistent token store.
 */
@Component
public class TokenUtil {

    // token -> email
    private final ConcurrentHashMap<String, String> tokenStore = new ConcurrentHashMap<>();

    /**
     * Generates a new unique token for the given email and stores it.
     */
    public String generateToken(String email) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenStore.put(token, email);
        return token;
    }

    /**
     * Validates a token and returns the associated email, or null if invalid.
     */
    public String validateToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return tokenStore.get(token);
    }

    /**
     * Invalidates (removes) a token — used during logout.
     */
    public void invalidateToken(String token) {
        tokenStore.remove(token);
    }
}
