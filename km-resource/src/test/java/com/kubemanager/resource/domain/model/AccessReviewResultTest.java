package com.kubemanager.resource.domain.model;

import com.kubemanager.resource.support.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AccessReviewResult 도메인 모델 단위 테스트")
class AccessReviewResultTest {

    @Test
    @DisplayName("허용된 접근 검토 결과를 생성하면 allowed가 true이다")
    void should_have_allowed_true_for_allowed_result() {
        AccessReviewResult result = TestFixtures.accessReviewAllowed();

        assertThat(result.allowed()).isTrue();
        assertThat(result.reason()).isNull();
    }

    @Test
    @DisplayName("거부된 접근 검토 결과를 생성하면 allowed가 false이고 reason이 있다")
    void should_have_allowed_false_and_reason_for_denied_result() {
        AccessReviewResult result = TestFixtures.accessReviewDenied();

        assertThat(result.allowed()).isFalse();
        assertThat(result.reason()).isNotBlank();
        assertThat(result.reason()).isEqualTo("User does not have permission");
    }

    @Test
    @DisplayName("허용된 결과를 직접 생성할 수 있다")
    void should_create_allowed_result_directly() {
        AccessReviewResult result = new AccessReviewResult(true, null);

        assertThat(result.allowed()).isTrue();
        assertThat(result.reason()).isNull();
    }

    @Test
    @DisplayName("거부된 결과에 커스텀 reason을 설정할 수 있다")
    void should_create_denied_result_with_custom_reason() {
        AccessReviewResult result = new AccessReviewResult(false, "RBAC: forbidden");

        assertThat(result.allowed()).isFalse();
        assertThat(result.reason()).isEqualTo("RBAC: forbidden");
    }

    @Test
    @DisplayName("허용 결과와 거부 결과는 allowed 필드가 다르다")
    void should_differ_in_allowed_field_between_allowed_and_denied() {
        AccessReviewResult allowed = new AccessReviewResult(true, null);
        AccessReviewResult denied = new AccessReviewResult(false, "Access denied");

        assertThat(allowed.allowed()).isNotEqualTo(denied.allowed());
    }

    @Test
    @DisplayName("reason이 있는 허용 결과도 생성할 수 있다")
    void should_create_allowed_result_with_reason() {
        AccessReviewResult result = new AccessReviewResult(true, "Admin access granted");

        assertThat(result.allowed()).isTrue();
        assertThat(result.reason()).isEqualTo("Admin access granted");
    }
}
