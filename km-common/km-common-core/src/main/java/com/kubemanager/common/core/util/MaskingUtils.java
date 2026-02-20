package com.kubemanager.common.core.util;

public final class MaskingUtils {

    private static final int VISIBLE_PREFIX = 4;
    private static final String MASK = "****";

    private MaskingUtils() {}

    public static String mask(String value) {
        if (value == null || value.length() <= VISIBLE_PREFIX) {
            return MASK;
        }
        return value.substring(0, VISIBLE_PREFIX) + MASK;
    }

    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return MASK;
        }
        var parts = email.split("@");
        return mask(parts[0]) + "@" + MASK;
    }
}
