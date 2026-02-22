package com.kubemanager.appstore.application.service;

import com.kubemanager.appstore.application.port.out.AppTemplatePersistencePort;
import com.kubemanager.appstore.application.port.out.AppVersionPersistencePort;
import com.kubemanager.appstore.support.TestFixtures;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private AppTemplatePersistencePort templatePersistencePort;

    @Mock
    private AppVersionPersistencePort versionPersistencePort;

    @InjectMocks
    private CatalogService catalogService;

    @Test
    void search_shouldReturnPageResponse() {
        var templates = List.of(TestFixtures.anAppTemplate(1L, "nginx"));
        var pageResponse = new PageResponse<>(templates, 1, 20, 1L, 1, false, false);
        when(templatePersistencePort.findAll(any(), any(), any(), any())).thenReturn(pageResponse);

        var pageRequest = new com.kubemanager.common.core.dto.PageRequest(1, 20, null, null);
        var result = catalogService.search(pageRequest, "networking", null);

        assertThat(result.items()).hasSize(1);
        assertThat(result.totalItems()).isEqualTo(1L);
    }

    @Test
    void getById_shouldReturnTemplate_whenExists() {
        var template = TestFixtures.anAppTemplate(1L, "nginx");
        when(templatePersistencePort.findById(1L)).thenReturn(Optional.of(template));

        var result = catalogService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.chartName()).isEqualTo("nginx");
    }

    @Test
    void getById_shouldThrowNotFound_whenNotExists() {
        when(templatePersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> catalogService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getVersions_shouldReturnVersionList() {
        var template = TestFixtures.anAppTemplate(1L, "nginx");
        var versions = List.of(
                TestFixtures.anAppVersion(1L, "1.0.0"),
                TestFixtures.anAppVersion(2L, "1.1.0")
        );

        when(templatePersistencePort.findById(1L)).thenReturn(Optional.of(template));
        when(versionPersistencePort.findByTemplateId(1L)).thenReturn(versions);

        var result = catalogService.getVersions(1L);

        assertThat(result).hasSize(2);
        verify(versionPersistencePort).findByTemplateId(1L);
    }

    @Test
    void getVersions_shouldThrowNotFound_whenTemplateNotExists() {
        when(templatePersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> catalogService.getVersions(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getVersion_shouldReturnVersion_whenExists() {
        var template = TestFixtures.anAppTemplate(1L, "nginx");
        var version = TestFixtures.anAppVersion(1L, "1.0.0");

        when(templatePersistencePort.findById(1L)).thenReturn(Optional.of(template));
        when(versionPersistencePort.findByTemplateIdAndChartVersion(1L, "1.0.0"))
                .thenReturn(Optional.of(version));

        var result = catalogService.getVersion(1L, "1.0.0");

        assertThat(result.chartVersion()).isEqualTo("1.0.0");
    }

    @Test
    void getVersion_shouldThrowNotFound_whenVersionNotExists() {
        var template = TestFixtures.anAppTemplate(1L, "nginx");
        when(templatePersistencePort.findById(1L)).thenReturn(Optional.of(template));
        when(versionPersistencePort.findByTemplateIdAndChartVersion(1L, "9.9.9"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> catalogService.getVersion(1L, "9.9.9"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getVersion_shouldThrowNotFound_whenTemplateNotExists() {
        when(templatePersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> catalogService.getVersion(99L, "1.0.0"))
                .isInstanceOf(NotFoundException.class);
    }
}
