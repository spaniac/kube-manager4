package com.kubemanager.common.core.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JsonUtils 단위 테스트")
class JsonUtilsTest {

    record SampleDto(String name, int value) {}

    @Test
    @DisplayName("객체를 JSON 문자열로 직렬화할 수 있다")
    void should_serialize_to_json_when_object_provided() {
        SampleDto dto = new SampleDto("test", 42);

        String json = JsonUtils.toJson(dto);

        assertThat(json).contains("\"name\":\"test\"");
        assertThat(json).contains("\"value\":42");
    }

    @Test
    @DisplayName("JSON 문자열을 객체로 역직렬화할 수 있다")
    void should_deserialize_from_json_when_json_string_provided() {
        String json = "{\"name\":\"test\",\"value\":42}";

        SampleDto dto = JsonUtils.fromJson(json, SampleDto.class);

        assertThat(dto.name()).isEqualTo("test");
        assertThat(dto.value()).isEqualTo(42);
    }

    @Test
    @DisplayName("null 직렬화 시 'null' 문자열을 반환한다")
    void should_return_null_string_when_null_object() {
        String json = JsonUtils.toJson(null);

        assertThat(json).isEqualTo("null");
    }

    @Test
    @DisplayName("Map 타입도 직렬화/역직렬화가 가능하다")
    void should_handle_map_when_provided() {
        Map<String, Object> map = Map.of("key", "value", "num", 1);

        String json = JsonUtils.toJson(map);

        assertThat(json).contains("\"key\":\"value\"");
        assertThat(json).contains("\"num\":1");
    }

    @Test
    @DisplayName("잘못된 JSON 역직렬화 시 IllegalArgumentException이 발생한다")
    void should_throw_exception_when_invalid_json() {
        String invalidJson = "not-valid-json";

        assertThatThrownBy(() -> JsonUtils.fromJson(invalidJson, SampleDto.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Failed to deserialize JSON");
    }

    @Test
    @DisplayName("getMapper()는 복사본 ObjectMapper를 반환한다")
    void should_return_copy_of_mapper_when_get_mapper_called() {
        var mapper1 = JsonUtils.getMapper();
        var mapper2 = JsonUtils.getMapper();

        assertThat(mapper1).isNotNull();
        assertThat(mapper1).isNotSameAs(mapper2);
    }
}
