package com.kubemanager.auth.application.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AuthService hashToken 유틸리티 테스트")
class AuthServiceHashTokenTest {

    @Test
    @DisplayName("동일한 토큰은 항상 동일한 해시를 반환한다")
    void should_return_same_hash_for_same_token() {
        String token = "my-test-refresh-token";

        String hash1 = AuthService.hashToken(token);
        String hash2 = AuthService.hashToken(token);

        assertThat(hash1).isEqualTo(hash2);
    }

    @Test
    @DisplayName("다른 토큰은 다른 해시를 반환한다")
    void should_return_different_hash_for_different_tokens() {
        String hash1 = AuthService.hashToken("token-a");
        String hash2 = AuthService.hashToken("token-b");

        assertThat(hash1).isNotEqualTo(hash2);
    }

    @Test
    @DisplayName("해시 결과는 64자 16진수 문자열이다")
    void should_return_64_char_hex_string() {
        String hash = AuthService.hashToken("any-token");

        assertThat(hash).hasSize(64);
        assertThat(hash).matches("[0-9a-f]+");
    }
}
