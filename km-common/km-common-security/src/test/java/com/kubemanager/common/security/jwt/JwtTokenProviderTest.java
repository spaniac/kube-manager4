package com.kubemanager.common.security.jwt;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtTokenProvider 단위 테스트")
class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;
    private JwtProperties props;

    @BeforeEach
    void setUp() {
        // 256-bit Base64 encoded secret
        String secret = Base64.getEncoder().encodeToString(
                "test-secret-key-for-jwt-provider-testing-32chars!!".getBytes()
        );
        props = new JwtProperties(secret, 3600L, 604800L);
        tokenProvider = new JwtTokenProvider(props);
    }

    @Test
    @DisplayName("액세스 토큰을 생성할 수 있다")
    void should_generate_access_token_when_claims_provided() {
        JwtClaims claims = new JwtClaims("user-1", "testuser", List.of("PLATFORM_ADMIN"));

        String token = tokenProvider.generateAccessToken(claims);

        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    @DisplayName("리프레시 토큰을 생성할 수 있다")
    void should_generate_refresh_token_when_user_id_provided() {
        String token = tokenProvider.generateRefreshToken("user-1");

        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    @DisplayName("유효한 토큰 검증 시 true를 반환한다")
    void should_return_true_when_valid_token() {
        JwtClaims claims = new JwtClaims("user-1", "testuser", List.of("PLATFORM_ADMIN"));
        String token = tokenProvider.generateAccessToken(claims);

        boolean valid = tokenProvider.validateToken(token);

        assertThat(valid).isTrue();
    }

    @Test
    @DisplayName("잘못된 형식의 토큰 검증 시 false를 반환한다")
    void should_return_false_when_malformed_token() {
        boolean valid = tokenProvider.validateToken("not.a.valid.token");

        assertThat(valid).isFalse();
    }

    @Test
    @DisplayName("null 토큰 검증 시 false를 반환한다")
    void should_return_false_when_null_token() {
        boolean valid = tokenProvider.validateToken(null);

        assertThat(valid).isFalse();
    }

    @Test
    @DisplayName("토큰에서 클레임을 추출할 수 있다")
    void should_extract_claims_when_valid_token() {
        JwtClaims original = new JwtClaims("user-42", "alice", List.of("CLUSTER_ADMIN", "WORKSPACE_MEMBER"));
        String token = tokenProvider.generateAccessToken(original);

        JwtClaims parsed = tokenProvider.parseToken(token);

        assertThat(parsed.userId()).isEqualTo("user-42");
        assertThat(parsed.username()).isEqualTo("alice");
        assertThat(parsed.roles()).containsExactlyInAnyOrder("CLUSTER_ADMIN", "WORKSPACE_MEMBER");
    }

    @Test
    @DisplayName("만료된 토큰 생성 시 다른 시크릿으로 검증하면 false를 반환한다")
    void should_return_false_when_token_signed_with_different_key() {
        String otherSecret = Base64.getEncoder().encodeToString(
                "different-secret-key-for-testing-32chars!!---".getBytes()
        );
        JwtProperties otherProps = new JwtProperties(otherSecret, 3600L, 604800L);
        JwtTokenProvider otherProvider = new JwtTokenProvider(otherProps);

        JwtClaims claims = new JwtClaims("user-1", "testuser", List.of());
        String token = otherProvider.generateAccessToken(claims);

        boolean valid = tokenProvider.validateToken(token);

        assertThat(valid).isFalse();
    }
}
