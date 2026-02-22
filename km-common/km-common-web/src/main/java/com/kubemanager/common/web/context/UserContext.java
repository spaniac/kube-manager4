package com.kubemanager.common.web.context;

import java.util.List;

public record UserContext(
        String userId,
        String username,
        List<String> roles
) {
    private static final ScopedValue<UserContext> CURRENT = ScopedValue.newInstance();

    public static UserContext current() {
        return CURRENT.orElse(null);
    }

    public static void run(UserContext ctx, Runnable action) {
        ScopedValue.where(CURRENT, ctx).run(action);
    }

    public boolean hasRole(String role) {
        return roles != null && roles.stream()
                .map(r -> r.toUpperCase().replace("-", "_"))
                .anyMatch(r -> r.equals(role));
    }

    public boolean isPlatformAdmin() {
        return hasRole("PLATFORM_ADMIN");
    }
}
