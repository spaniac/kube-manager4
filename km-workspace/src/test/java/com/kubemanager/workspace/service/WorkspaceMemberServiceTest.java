package com.kubemanager.workspace.service;

import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.workspace.application.port.out.ClusterServicePort;
import com.kubemanager.workspace.application.port.out.WorkspaceEventPort;
import com.kubemanager.workspace.application.port.out.WorkspacePersistencePort;
import com.kubemanager.workspace.application.service.WorkspaceMemberService;
import com.kubemanager.workspace.support.TestFixtures;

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
class WorkspaceMemberServiceTest {

    @Mock
    private WorkspacePersistencePort persistencePort;

    @Mock
    private WorkspaceEventPort eventPort;

    @Mock
    private ClusterServicePort clusterServicePort;

    @InjectMocks
    private WorkspaceMemberService memberService;

    @Test
    void addMember_shouldSucceed_whenNotAlreadyMember() {
        var member = TestFixtures.aWorkspaceMember(1L, 2L);
        when(persistencePort.findMemberByWorkspaceAndUser(1L, 2L)).thenReturn(Optional.empty());
        when(persistencePort.saveMember(any())).thenReturn(member);

        var result = memberService.addMember(1L, 2L, 1L);

        assertThat(result.userId()).isEqualTo(2L);
        verify(eventPort).publish(any());
    }

    @Test
    void addMember_shouldThrowConflict_whenAlreadyMember() {
        var existing = TestFixtures.aWorkspaceMember(1L, 2L);
        when(persistencePort.findMemberByWorkspaceAndUser(1L, 2L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> memberService.addMember(1L, 2L, 1L))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void removeMember_shouldDelete_whenMemberExists() {
        var member = TestFixtures.aWorkspaceMember(1L, 2L);
        when(persistencePort.findMemberByWorkspaceAndUser(1L, 2L)).thenReturn(Optional.of(member));

        memberService.removeMember(1L, 2L);

        verify(persistencePort).deleteMember(1L, 2L);
    }

    @Test
    void removeMember_shouldThrowNotFound_whenMemberNotExists() {
        when(persistencePort.findMemberByWorkspaceAndUser(1L, 99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> memberService.removeMember(1L, 99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void listMembers_shouldReturnAllMembers() {
        var members = List.of(TestFixtures.aWorkspaceMember(1L, 2L), TestFixtures.aWorkspaceMember(1L, 3L));
        when(persistencePort.findMembersByWorkspace(1L)).thenReturn(members);

        var result = memberService.listMembers(1L);

        assertThat(result).hasSize(2);
    }

    @Test
    void bind_shouldSucceed_whenClusterExistsAndNotAlreadyBound() {
        var binding = TestFixtures.aNamespaceBinding(1L, 1L, "default");
        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        when(persistencePort.existsBinding(1L, "default")).thenReturn(false);
        when(persistencePort.saveBinding(any())).thenReturn(binding);

        var result = memberService.bind(1L, 1L, "default");

        assertThat(result.namespace()).isEqualTo("default");
        verify(eventPort).publish(any());
    }

    @Test
    void bind_shouldThrowConflict_whenAlreadyBound() {
        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        when(persistencePort.existsBinding(1L, "default")).thenReturn(true);

        assertThatThrownBy(() -> memberService.bind(1L, 1L, "default"))
                .isInstanceOf(ConflictException.class);
    }
}
