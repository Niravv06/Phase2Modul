package com.finpilot.onboarding.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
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
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "priorities", columnDefinition = "jsonb", nullable = false)
    private List<String> priorities = List.of();
    @Column(name = "time_horizon")
    private String timeHorizon;
    @Column(name = "goal_name")
    private String goalName;
    @Column(name = "goal_category")
    private String goalCategory;
    @Column(name = "goal_target_amount")
    private BigDecimal goalTargetAmount;
    @Column(name = "goal_target_date")
    private LocalDate goalTargetDate;
    @Column(name = "goal_monthly_contribution")
    private BigDecimal goalMonthlyContribution;
    @Column(name = "goal_current_savings")
    private BigDecimal goalCurrentSavings;
    @Column(name = "goal_completed", nullable = false)
    private boolean goalCompleted;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    @Column(name = "primary_currency")
    private String primaryCurrency;
    @Column(name = "base_currency")
    private String baseCurrency;
    @Column(name = "display_currency")
    private String displayCurrency;
    @Column(name = "preferred_language")
    private String preferredLanguage;
    @Column(name = "timezone")
    private String timezone;
    @Column(name = "date_format")
    private String dateFormat;
    @Column(name = "number_format")
    private String numberFormat;
    @Column(name = "country")
    private String country;
    @Column(name = "monthly_savings_target", precision = 38, scale = 4)
    private BigDecimal monthlySavingsTarget;
    protected FinancialPreferencesEntity() {}
    public FinancialPreferencesEntity(UUID userId) { this.userId = userId; }
    public UUID getUserId() { return userId; }
    public String getPrimaryGoal() { return primaryGoal; }
    public String getCurrency() { return currency; }
    public boolean isEmailNotifications() { return emailNotifications; }
    public List<String> getPriorities() { return priorities; }
    public String getTimeHorizon() { return timeHorizon; }
    public String getGoalName() { return goalName; }
    public String getGoalCategory() { return goalCategory; }
    public BigDecimal getGoalTargetAmount() { return goalTargetAmount; }
    public LocalDate getGoalTargetDate() { return goalTargetDate; }
    public BigDecimal getGoalMonthlyContribution() { return goalMonthlyContribution; }
    public BigDecimal getGoalCurrentSavings() { return goalCurrentSavings; }
    public boolean isGoalCompleted() { return goalCompleted; }
    public String getPrimaryCurrency() { return primaryCurrency; }
    public String getBaseCurrency() { return baseCurrency; }
    public String getDisplayCurrency() { return displayCurrency; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public String getTimezone() { return timezone; }
    public String getDateFormat() { return dateFormat; }
    public String getNumberFormat() { return numberFormat; }
    public String getCountry() { return country; }
    public BigDecimal getMonthlySavingsTarget() { return monthlySavingsTarget; }
    public void update(String goal, String currency, Boolean notifications) {
        this.primaryGoal = goal;
        if (currency != null && !currency.isBlank()) this.currency = currency.toUpperCase(java.util.Locale.ROOT);
        if (notifications != null) this.emailNotifications = notifications;
        this.updatedAt = Instant.now();
    }
    public void updateGuided(String goal, String currency, Boolean notifications, List<String> priorities, String timeHorizon) {
        update(goal, currency, notifications);
        this.priorities = priorities == null ? List.of() : priorities;
        this.timeHorizon = timeHorizon;
        this.updatedAt = Instant.now();
    }
    public void updateDisplayCurrency(String currency) {
        if (currency == null || currency.isBlank()) return;
        this.displayCurrency = currency.toUpperCase(java.util.Locale.ROOT);
        this.updatedAt = Instant.now();
    }
    public void updateInternationalPreferences(com.finpilot.onboarding.dto.OnboardingDtos.FinancialPreferencesUpgrade body) {
        if (body.country() != null) this.country = body.country();
        if (body.primaryCurrency() != null) this.primaryCurrency = body.primaryCurrency();
        if (body.baseCurrency() != null) this.baseCurrency = body.baseCurrency();
        if (body.displayCurrency() != null) this.displayCurrency = body.displayCurrency();
        this.primaryCurrency = this.primaryCurrency == null ? this.currency : this.primaryCurrency.toUpperCase();
        this.baseCurrency = this.baseCurrency == null ? this.primaryCurrency : this.baseCurrency.toUpperCase();
        this.displayCurrency = this.displayCurrency == null ? this.baseCurrency : this.displayCurrency.toUpperCase();
        this.currency = this.baseCurrency;
        if (body.preferredLanguage() != null) this.preferredLanguage = body.preferredLanguage();
        if (body.timezone() != null) this.timezone = body.timezone();
        if (body.dateFormat() != null) this.dateFormat = body.dateFormat();
        if (body.numberFormat() != null) this.numberFormat = body.numberFormat();
        this.priorities = body.priorities() == null ? this.priorities : body.priorities();
        if (body.monthlySavingsTarget() != null || body.country() != null) {
            this.monthlySavingsTarget = body.monthlySavingsTarget();
        }
        this.updatedAt = Instant.now();
    }
    public void updateGoal(String name, String category, BigDecimal targetAmount, LocalDate targetDate,
                           BigDecimal monthlyContribution, BigDecimal currentSavings, boolean completed) {
        this.goalName = name;
        this.goalCategory = category;
        this.goalTargetAmount = targetAmount;
        this.goalTargetDate = targetDate;
        this.goalMonthlyContribution = monthlyContribution;
        this.goalCurrentSavings = currentSavings;
        this.goalCompleted = completed;
        this.updatedAt = Instant.now();
    }
}
