package com.kubemanager.auth.application.port.in;

public interface ChangePasswordUseCase {

    record ChangePasswordCommand(Long userId, String currentPassword, String newPassword) {}

    void changePassword(ChangePasswordCommand command);
}
