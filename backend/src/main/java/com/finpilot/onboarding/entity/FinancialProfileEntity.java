package com.finpilot.onboarding.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "financial_profiles")
public class FinancialProfileEntity {
    @Id
    @Column(name = "user_id")
    private UUID userId;
    private Integer age;
    private String country;
    @Column(nullable = false)
    private Integer dependents = 0;
    @Column(name = "monthly_income")
    private java.math.BigDecimal monthlyIncome;
    @Column(name = "monthly_expenses")
    private java.math.BigDecimal monthlyExpenses;
    @Column(name = "monthly_emis")
    private java.math.BigDecimal monthlyEmis;
    private java.math.BigDecimal obligations;
    @Column(name = "experience_years")
    private java.math.BigDecimal experienceYears;
    @Column(name = "experience_level")
    private String experienceLevel;
    @Column(name = "current_step", nullable = false)
    private Integer currentStep = 0;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected FinancialProfileEntity() {}
    public FinancialProfileEntity(UUID userId) { this.userId = userId; }
    public UUID getUserId() { return userId; }
    public Integer getAge() { return age; }
    public String getCountry() { return country; }
    public Integer getDependents() { return dependents; }
    public java.math.BigDecimal getMonthlyIncome() { return monthlyIncome; }
    public java.math.BigDecimal getMonthlyExpenses() { return monthlyExpenses; }
    public java.math.BigDecimal getMonthlyEmis() { return monthlyEmis; }
    public java.math.BigDecimal getObligations() { return obligations; }
    public java.math.BigDecimal getExperienceYears() { return experienceYears; }
    public String getExperienceLevel() { return experienceLevel; }
    public Integer getCurrentStep() { return currentStep; }
    public void personal(Integer age, String country, Integer dependents) { this.age = age; this.country = country; this.dependents = dependents; touch(2); }
    public void income(java.math.BigDecimal income, java.math.BigDecimal expenses, java.math.BigDecimal emis, java.math.BigDecimal obligations) {
        this.monthlyIncome = income; this.monthlyExpenses = expenses; this.monthlyEmis = emis; this.obligations = obligations; touch(3);
    }
    public void experience(java.math.BigDecimal years, String level) { this.experienceYears = years; this.experienceLevel = level; touch(5); }
    public void completeStep(int step) { touch(step); }
    private void touch(int step) { this.currentStep = Math.max(this.currentStep, step); this.updatedAt = Instant.now(); }
}
