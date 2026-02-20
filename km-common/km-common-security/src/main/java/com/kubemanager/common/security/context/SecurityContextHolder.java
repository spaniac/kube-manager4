package com.kubemanager.common.security.context;

import java.util.List;

/**
 * Holds the current authenticated user's identity in a ThreadLocal.
 * Filters (e.g. JwtAuthenticationFilter) must call {@link #set} on
 * every request and {@link #clear} in a finally block.
 */
public final class SecurityContextHolder {

    public record UserPrincipal(String userId, String username, List<String> roles) {}

    private static final ThreadLocal<UserPrincipal> CONTEXT = new ThreadLocal<>();

    private SecurityContextHolder() {}

    public static void set(UserPrincipal principal) {
        CONTEXT.set(principal);
    }

    public static UserPrincipal current() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
