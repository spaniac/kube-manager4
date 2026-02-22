package com.kubemanager.common.core.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MaskingUtils 단위 테스트")
class MaskingUtilsTest {

    @Test
    @DisplayName("이메일 주소를 마스킹할 수 있다")
    void should_mask_email_when_valid_email_provided() {
        String masked = MaskingUtils.maskEmail("testuser@example.com");

        assertThat(masked).contains("@");
        assertThat(masked).contains("****");
        assertThat(masked).startsWith("test");
        assertThat(masked).doesNotContain("testuser");
    }

    @Test
    @DisplayName("null 이메일 마스킹 시 **** 를 반환한다")
    void should_return_mask_when_null_email() {
        String masked = MaskingUtils.maskEmail(null);

        assertThat(masked).isEqualTo("****");
    }

    @Test
    @DisplayName("@ 기호가 없는 이메일 마스킹 시 **** 를 반환한다")
    void should_return_mask_when_invalid_email_format() {
        String masked = MaskingUtils.maskEmail("notanemail");

        assertThat(masked).isEqualTo("****");
    }

    @Test
    @DisplayName("짧은 값 마스킹 시 **** 를 반환한다")
    void should_return_mask_when_short_value() {
        String masked = MaskingUtils.mask("abc");

        assertThat(masked).isEqualTo("****");
    }

    @Test
    @DisplayName("null 값 마스킹 시 **** 를 반환한다")
    void should_return_mask_when_null_value() {
        String masked = MaskingUtils.mask(null);

        assertThat(masked).isEqualTo("****");
    }

    @Test
    @DisplayName("긴 값 마스킹 시 앞 4자리 + **** 를 반환한다")
    void should_show_prefix_and_mask_when_long_value() {
        String masked = MaskingUtils.mask("mySecretToken12345");

        assertThat(masked).isEqualTo("mySe****");
    }

    @Test
    @DisplayName("4자리 정확히 되는 값 마스킹 시 **** 를 반환한다")
    void should_return_mask_when_exactly_four_chars() {
        String masked = MaskingUtils.mask("abcd");

        assertThat(masked).isEqualTo("****");
    }
}
