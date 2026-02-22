package com.kubemanager.common.core.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PageRequest 단위 테스트")
class PageRequestTest {

    @Test
    @DisplayName("기본 생성자는 page=1, size=20을 반환한다")
    void should_have_default_values_when_no_args_constructor() {
        PageRequest request = new PageRequest();

        assertThat(request.page()).isEqualTo(1);
        assertThat(request.size()).isEqualTo(20);
        assertThat(request.sort()).isNull();
        assertThat(request.search()).isNull();
    }

    @Test
    @DisplayName("커스텀 페이지/사이즈로 생성할 수 있다")
    void should_use_custom_page_and_size_when_provided() {
        PageRequest request = new PageRequest(3, 50, null, null);

        assertThat(request.page()).isEqualTo(3);
        assertThat(request.size()).isEqualTo(50);
    }

    @Test
    @DisplayName("page가 0 이하이면 1로 보정된다")
    void should_normalize_page_when_zero_or_negative() {
        PageRequest request = new PageRequest(0, 10, null, null);

        assertThat(request.page()).isEqualTo(1);
    }

    @Test
    @DisplayName("size가 0 이하이면 20으로 보정된다")
    void should_normalize_size_when_zero_or_negative() {
        PageRequest request = new PageRequest(1, 0, null, null);

        assertThat(request.size()).isEqualTo(20);
    }

    @Test
    @DisplayName("sort 없이 toSpringPageable을 호출하면 unsorted가 반환된다")
    void should_return_unsorted_when_no_sort() {
        PageRequest request = new PageRequest(1, 20, null, null);

        org.springframework.data.domain.PageRequest springPage = request.toSpringPageable();

        assertThat(springPage.getPageNumber()).isEqualTo(0);
        assertThat(springPage.getPageSize()).isEqualTo(20);
        assertThat(springPage.getSort().isUnsorted()).isTrue();
    }

    @Test
    @DisplayName("sort 파라미터로 오름차순 정렬 PageRequest를 반환한다")
    void should_return_asc_sort_when_sort_field_only() {
        PageRequest request = new PageRequest(1, 20, "name", null);

        org.springframework.data.domain.PageRequest springPage = request.toSpringPageable();

        assertThat(springPage.getSort().getOrderFor("name")).isNotNull();
        assertThat(springPage.getSort().getOrderFor("name").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    @DisplayName("sort 파라미터에 desc를 지정하면 내림차순 정렬된다")
    void should_return_desc_sort_when_desc_specified() {
        PageRequest request = new PageRequest(2, 10, "createdAt,desc", null);

        org.springframework.data.domain.PageRequest springPage = request.toSpringPageable();

        assertThat(springPage.getPageNumber()).isEqualTo(1);
        assertThat(springPage.getSort().getOrderFor("createdAt")).isNotNull();
        assertThat(springPage.getSort().getOrderFor("createdAt").getDirection()).isEqualTo(Sort.Direction.DESC);
    }
}
