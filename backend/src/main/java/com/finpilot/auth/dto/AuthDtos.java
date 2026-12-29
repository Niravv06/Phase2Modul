package com.finpilot.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(@NotBlank @Size(max = 80) String firstName, @NotBlank @Size(max = 80) String lastName, @NotBlank @Email @Size(max = 254) String email, @NotBlank @Size(min = 8, max = 72) String password) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record TokenRequest(@NotBlank String refreshToken) {}
    public record TokenResponse(String accessToken, String refreshToken, UserResponse user) {}
    public record UserResponse(UUID id, String firstName, String lastName, String email, boolean onboardingCompleted, boolean emailVerified) {}
    public record ProfileResponse(UUID id, String firstName, String lastName, String email, boolean onboardingCompleted, boolean emailVerified, String phoneNumber, String timezone, String currency, boolean emailNotifications) {}
    public record EmailRequest(@NotBlank @Email String email) {}
    public record ResetPasswordRequest(@NotBlank String token, @NotBlank @Size(min = 8, max = 72) String newPassword) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword, @NotBlank @Size(min = 8, max = 72) String newPassword) {}
    public record ProfileRequest(@NotBlank @Size(max = 80) String firstName, @NotBlank @Size(max = 80) String lastName, @Size(max = 30) String phoneNumber, @Size(max = 80) String timezone, @Size(min = 3, max = 3) String currency) {}
    public record SettingsRequest(@Size(min = 3, max = 3) String currency, Boolean emailNotifications, @Size(max = 80) String timezone) {}
    public record SessionResponse(UUID id, Instant createdAt, Instant lastUsedAt, Instant expiresAt, String userAgent) {}
}
