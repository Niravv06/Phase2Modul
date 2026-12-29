package com.finpilot.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_profiles")
public class UserProfileEntity {
    @Id
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "phone_number")
    private String phoneNumber;
    @Column(name = "timezone")
    private String timezone;
    @Column(name = "currency", nullable = false)
    private String currency = "USD";
    @Column(name = "email_notifications", nullable = false)
    private boolean emailNotifications = true;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected UserProfileEntity() {}
    public UserProfileEntity(UUID userId) { this.userId = userId; }
    public UUID getUserId() { return userId; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getTimezone() { return timezone; }
    public String getCurrency() { return currency; }
    public boolean isEmailNotifications() { return emailNotifications; }
    public void update(String phoneNumber, String timezone, String currency) {
        this.phoneNumber = phoneNumber;
        this.timezone = timezone;
        if (currency != null && !currency.isBlank()) this.currency = currency.toUpperCase(java.util.Locale.ROOT);
        this.updatedAt = Instant.now();
    }
    public void updateSettings(String currency, Boolean emailNotifications) {
        this.currency = currency == null || currency.isBlank() ? this.currency : currency.toUpperCase();
        if (emailNotifications != null) this.emailNotifications = emailNotifications;
        this.updatedAt = Instant.now();
    }
    public void updateSettings(String currency, Boolean emailNotifications, String timezone) {
        updateSettings(currency, emailNotifications);
        if (timezone != null && !timezone.isBlank()) this.timezone = timezone;
        this.updatedAt = Instant.now();
    }
}
