package com.kubemanager.devops.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.devops.application.port.in.ManageCredentialUseCase;
import com.kubemanager.devops.application.port.out.GitCredentialPersistencePort;
import com.kubemanager.devops.domain.model.CredentialType;
import com.kubemanager.devops.domain.model.GitCredential;
import com.kubemanager.devops.support.TestFixtures;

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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CredentialServiceTest {

    @Mock
    private GitCredentialPersistencePort persistencePort;

    @InjectMocks
    private CredentialService credentialService;

    @Test
    void create_shouldSucceed_whenNameIsUnique() {
        var command = new ManageCredentialUseCase.CreateCredentialCommand(
                "new-cred", 1L, CredentialType.TOKEN, "token-data", 1L);
        var saved = TestFixtures.aCredential(1L, "new-cred");

        when(persistencePort.existsByNameAndWorkspaceId("new-cred", 1L)).thenReturn(false);
        when(persistencePort.save(any())).thenReturn(saved);

        var result = credentialService.create(command);

        assertThat(result.name()).isEqualTo("new-cred");
        verify(persistencePort).save(any());
    }

    @Test
    void create_shouldThrowConflict_whenNameDuplicate() {
        var command = new ManageCredentialUseCase.CreateCredentialCommand(
                "existing", 1L, CredentialType.TOKEN, "token-data", 1L);

        when(persistencePort.existsByNameAndWorkspaceId("existing", 1L)).thenReturn(true);

        assertThatThrownBy(() -> credentialService.create(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void getById_shouldReturnCredential_whenExists() {
        var credential = TestFixtures.aCredential(1L, "cred");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(credential));

        var result = credentialService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("cred");
    }

    @Test
    void getById_shouldThrowNotFound_whenNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> credentialService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void list_shouldReturnPageResponse() {
        var creds = List.of(TestFixtures.aCredential(1L, "cred1"));
        var pageResponse = new PageResponse<>(creds, 0, 20, 1L, 1, false, false);
        when(persistencePort.findAll(any(), any())).thenReturn(pageResponse);

        var pageRequest = new com.kubemanager.common.core.dto.PageRequest(1, 20, null, null);
        var result = credentialService.list(pageRequest, 1L);

        assertThat(result.items()).hasSize(1);
    }

    @Test
    void delete_shouldDeleteById_whenCredentialExists() {
        var credential = TestFixtures.aCredential(1L, "cred");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(credential));

        credentialService.delete(1L);

        verify(persistencePort).deleteById(1L);
    }

    @Test
    void delete_shouldThrowNotFound_whenCredentialNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> credentialService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }
}
