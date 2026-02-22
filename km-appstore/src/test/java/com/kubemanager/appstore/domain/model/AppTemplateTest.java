package com.kubemanager.appstore.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AppTemplateTest {

    @Test
    void shouldCreateAppTemplate() {
        var now = Instant.now();
        var template = new AppTemplate(
                1L, 1L, "nginx", "NGINX", "A web server",
                "https://example.com/icon.png", "networking",
                "https://nginx.org", List.of("https://github.com/nginx"),
                List.of("nginx", "web"), false, now, now
        );

        assertThat(template.id()).isEqualTo(1L);
        assertThat(template.chartRepoId()).isEqualTo(1L);
        assertThat(template.chartName()).isEqualTo("nginx");
        assertThat(template.displayName()).isEqualTo("NGINX");
        assertThat(template.description()).isEqualTo("A web server");
        assertThat(template.category()).isEqualTo("networking");
        assertThat(template.keywords()).containsExactly("nginx", "web");
        assertThat(template.isFeatured()).isFalse();
    }

    @Test
    void shouldSupportNullableFields() {
        var template = new AppTemplate(
                null, 1L, "redis", null, null,
                null, null, null, null, null,
                false, Instant.now(), Instant.now()
        );

        assertThat(template.id()).isNull();
        assertThat(template.displayName()).isNull();
        assertThat(template.iconUrl()).isNull();
        assertThat(template.sourceUrls()).isNull();
        assertThat(template.keywords()).isNull();
    }
}
