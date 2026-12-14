package com.example.gep.application.auth;

/** Input of the change password use case. */
public record ChangePasswordCommand(Long userId, String currentPassword, String newPassword) {
}
