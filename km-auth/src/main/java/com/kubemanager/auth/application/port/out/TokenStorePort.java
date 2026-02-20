package com.kubemanager.auth.application.port.out;

public interface TokenStorePort {

    void blacklistAccessToken(String token, long ttlSeconds);

    boolean isBlacklisted(String token);
}
