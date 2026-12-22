package com.finpilot.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true, length = 254)
    private String email;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;
    @Column(name = "last_name", nullable = false, length = 80)
    private String lastName;
    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;
    @Column(name = "onboarding_completed", nullable = false)
    private boolean onboardingCompleted;
    @Column(name = "verification_token_hash")
    private String verificationTokenHash;
    @Column(name = "verification_token_expires_at")
    private Instant verificationTokenExpiresAt;
    @Column(name = "password_reset_token_hash")
    private String passwordResetTokenHash;
    @Column(name = "password_reset_expires_at")
    private Instant passwordResetExpiresAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserEntity() {}

    public UserEntity(String email, String passwordHash, String firstName, String lastName) {
        this.id = UUID.randomUUID();
        this.email = email.toLowerCase().trim();
        this.passwordHash = passwordHash;
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public boolean isEmailVerified() { return emailVerified; }
    public boolean isOnboardingCompleted() { return onboardingCompleted; }
    public String getVerificationTokenHash() { return verificationTokenHash; }
    public Instant getVerificationTokenExpiresAt() { return verificationTokenExpiresAt; }
    public String getPasswordResetTokenHash() { return passwordResetTokenHash; }
    public Instant getPasswordResetExpiresAt() { return passwordResetExpiresAt; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; this.verificationTokenHash = null; this.verificationTokenExpiresAt = null; }
    public void setOnboardingCompleted(boolean value) { this.onboardingCompleted = value; this.updatedAt = Instant.now(); }
    public void setVerificationToken(String hash, Instant expiresAt) { this.verificationTokenHash = hash; this.verificationTokenExpiresAt = expiresAt; }
    public void setPasswordResetToken(String hash, Instant expiresAt) { this.passwordResetTokenHash = hash; this.passwordResetExpiresAt = expiresAt; }
    public void setPasswordHash(String value) { this.passwordHash = value; this.passwordResetTokenHash = null; this.passwordResetExpiresAt = null; this.updatedAt = Instant.now(); }
    public void updateName(String first, String last) { this.firstName = first.trim(); this.lastName = last.trim(); this.updatedAt = Instant.now(); }
}
