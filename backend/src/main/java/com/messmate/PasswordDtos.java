package com.messmate;

// The shapes of the data used to change a password
public final class PasswordDtos {

    private PasswordDtos() { }

    public record ChangePasswordRequest(String currentPassword, String newPassword) { }

    // A fresh login token, so the person stays logged in on this device
    public record TokenResponse(String token) { }
}
