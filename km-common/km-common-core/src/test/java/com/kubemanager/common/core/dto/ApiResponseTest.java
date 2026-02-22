package com.kubemanager.common.core.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ApiResponse 단위 테스트")
class ApiResponseTest {

    @Test
    @DisplayName("데이터가 있는 성공 응답을 생성할 수 있다")
    void should_create_success_response_when_data_provided() {
        String data = "test-data";

        ApiResponse<String> response = ApiResponse.of(data);

        assertThat(response.data()).isEqualTo("test-data");
        assertThat(response.meta()).isNotNull();
        assertThat(response.meta().timestamp()).isNotNull();
    }

    @Test
    @DisplayName("null 데이터로 응답을 생성할 수 있다")
    void should_create_response_when_null_data() {
        ApiResponse<Object> response = ApiResponse.of(null);

        assertThat(response.data()).isNull();
        assertThat(response.meta()).isNotNull();
    }

    @Test
    @DisplayName("페이지 응답을 래핑할 수 있다")
    void should_wrap_page_response_when_page_provided() {
        var items = java.util.List.of("item1", "item2");
        PageResponse<String> page = new PageResponse<>(items, 1, 20, 2L, 1, false, false);

        ApiResponse<PageResponse<String>> response = ApiResponse.ofPage(page);

        assertThat(response.data()).isNotNull();
        assertThat(response.data().items()).hasSize(2);
        assertThat(response.meta()).isNotNull();
    }

    @Test
    @DisplayName("메타 정보에 타임스탬프가 포함된다")
    void should_include_timestamp_in_meta() {
        var before = java.time.Instant.now().minusMillis(10);

        ApiResponse<String> response = ApiResponse.of("data");

        assertThat(response.meta().timestamp()).isAfterOrEqualTo(before);
    }
}
