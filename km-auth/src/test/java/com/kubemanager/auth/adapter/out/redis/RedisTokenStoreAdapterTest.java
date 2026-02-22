package com.kubemanager.auth.adapter.out.redis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("RedisTokenStoreAdapter 단위 테스트")
@ExtendWith(MockitoExtension.class)
class RedisTokenStoreAdapterTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private RedisTokenStoreAdapter adapter;

    @Test
    @DisplayName("액세스 토큰을 블랙리스트에 저장해야 한다")
    void should_storeToken_when_blacklistAccessToken() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        String token = "test-access-token";
        long ttl = 3600L;

        adapter.blacklistAccessToken(token, ttl);

        verify(valueOperations).set(
                eq("auth:blacklist:" + token),
                eq("revoked"),
                eq(Duration.ofSeconds(ttl))
        );
    }

    @Test
    @DisplayName("블랙리스트에 있는 토큰은 isBlacklisted가 true를 반환해야 한다")
    void should_returnTrue_when_tokenIsBlacklisted() {
        String token = "blacklisted-token";
        when(redisTemplate.hasKey("auth:blacklist:" + token)).thenReturn(Boolean.TRUE);

        boolean result = adapter.isBlacklisted(token);

        assertThat(result).isTrue();
        verify(redisTemplate).hasKey("auth:blacklist:" + token);
    }

    @Test
    @DisplayName("블랙리스트에 없는 토큰은 isBlacklisted가 false를 반환해야 한다")
    void should_returnFalse_when_tokenNotBlacklisted() {
        String token = "valid-token";
        when(redisTemplate.hasKey("auth:blacklist:" + token)).thenReturn(Boolean.FALSE);

        boolean result = adapter.isBlacklisted(token);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Redis가 null을 반환하면 isBlacklisted는 false를 반환해야 한다")
    void should_returnFalse_when_redisReturnsNull() {
        String token = "null-check-token";
        when(redisTemplate.hasKey("auth:blacklist:" + token)).thenReturn(null);

        boolean result = adapter.isBlacklisted(token);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("TTL이 올바르게 적용되어야 한다")
    void should_applyCorrectTtl_when_blacklistToken() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        String token = "ttl-test-token";
        long ttlSeconds = 1800L;

        adapter.blacklistAccessToken(token, ttlSeconds);

        verify(valueOperations).set(
                eq("auth:blacklist:" + token),
                eq("revoked"),
                eq(Duration.ofSeconds(1800L))
        );
    }
}
