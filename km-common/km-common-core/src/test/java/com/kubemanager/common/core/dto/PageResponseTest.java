package com.kubemanager.common.core.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PageResponse 단위 테스트")
class PageResponseTest {

    @Test
    @DisplayName("Spring Page로부터 PageResponse를 생성할 수 있다")
    void should_create_from_spring_page() {
        var items = List.of("a", "b", "c");
        var springPage = new PageImpl<>(items, PageRequest.of(0, 10), 3);

        PageResponse<String> response = PageResponse.from(springPage);

        assertThat(response.items()).containsExactly("a", "b", "c");
        assertThat(response.page()).isEqualTo(1);
        assertThat(response.size()).isEqualTo(10);
        assertThat(response.totalItems()).isEqualTo(3);
        assertThat(response.totalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("다음 페이지가 있을 때 hasNext가 true를 반환한다")
    void should_return_true_when_has_next_page() {
        var items = List.of("a", "b");
        var springPage = new PageImpl<>(items, PageRequest.of(0, 2), 10);

        PageResponse<String> response = PageResponse.from(springPage);

        assertThat(response.hasNext()).isTrue();
        assertThat(response.hasPrevious()).isFalse();
    }

    @Test
    @DisplayName("이전 페이지가 있을 때 hasPrevious가 true를 반환한다")
    void should_return_true_when_has_previous_page() {
        var items = List.of("c", "d");
        var springPage = new PageImpl<>(items, PageRequest.of(1, 2), 10);

        PageResponse<String> response = PageResponse.from(springPage);

        assertThat(response.hasPrevious()).isTrue();
        assertThat(response.page()).isEqualTo(2);
    }

    @Test
    @DisplayName("빈 페이지를 처리할 수 있다")
    void should_handle_empty_page() {
        var springPage = new PageImpl<String>(Collections.emptyList(), PageRequest.of(0, 20), 0);

        PageResponse<String> response = PageResponse.from(springPage);

        assertThat(response.items()).isEmpty();
        assertThat(response.totalItems()).isEqualTo(0);
        assertThat(response.totalPages()).isEqualTo(0);
        assertThat(response.hasNext()).isFalse();
        assertThat(response.hasPrevious()).isFalse();
    }
}
