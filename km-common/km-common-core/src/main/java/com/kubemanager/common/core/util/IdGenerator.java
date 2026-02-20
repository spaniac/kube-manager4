package com.kubemanager.common.core.util;

import java.util.UUID;

public final class IdGenerator {

    private IdGenerator() {}

    public static String uuid() {
        return UUID.randomUUID().toString();
    }

    public static String shortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
