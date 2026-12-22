package com.placement.campus_placement_system.config;

import com.placement.campus_placement_system.auth.security.CustomUserDetails;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;

/**
 * Helper for extracting authenticated principal details from Spring Security without trusting client input.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static CustomUserDetails getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("Authentication is required");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails userDetails) {
            return userDetails;
        }
        throw new AuthenticationCredentialsNotFoundException("Invalid authentication principal");
    }

    public static Long getCurrentUserId(Authentication authentication) {
        return getCurrentUser(authentication).getUserId();
    }
}
