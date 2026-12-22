package com.finpilot.onboarding.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "financial_preferences")
public class FinancialPreferencesEntity {
    @Id
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "primary_goal")
    private String primaryGoal;
    @Column(nullable = false)
    private String currency = "USD";
    @Column(name = "email_notifications", nullable = false)
    private boolean emailNotifications = true;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    protected FinancialPreferencesEntity() {}
    public FinancialPreferencesEntity(UUID userId) { this.userId = userId; }
    public UUID getUserId() { return userId; }
    public String getPrimaryGoal() { return primaryGoal; }
    public String getCurrency() { return currency; }
    public boolean isEmailNotifications() { return emailNotifications; }
    public void update(String goal, String currency, Boolean notifications) {
        this.primaryGoal = goal;
        this.currency = currency == null || currency.isBlank() ? "USD" : currency.toUpperCase();
        if (notifications != null) this.emailNotifications = notifications;
        this.updatedAt = Instant.now();
    }
}
