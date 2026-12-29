package com.finpilot.onboarding.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Lob;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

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
    @Column(name = "existing_savings")
    private java.math.BigDecimal existingSavings;
    @Column(name = "suggested_savings")
    private java.math.BigDecimal suggestedSavings;
    @Column(name = "income_estimated", nullable = false)
    private boolean incomeEstimated;
    @Column(name = "expenses_estimated", nullable = false)
    private boolean expensesEstimated;
    @Column(name = "emis_estimated", nullable = false)
    private boolean emisEstimated;
    @Column(name = "income_range")
    private String incomeRange;
    @Column(name = "expenses_range")
    private String expensesRange;
    @Column(name = "emis_range")
    private String emisRange;
    @Column(name = "experience_years")
    private java.math.BigDecimal experienceYears;
    @Column(name = "experience_level")
    private String experienceLevel;
    @Column(name = "current_step", nullable = false)
    private Integer currentStep = 0;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    @Column(name = "full_name")
    private String fullName;
    @Column(name = "age_range")
    private String ageRange;
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    @Column(name = "employment_status")
    private String employmentStatus;
    @Column(name = "occupation")
    private String occupation;
    @Column(name = "household_size")
    private Integer householdSize;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "income_sources", columnDefinition = "jsonb")
    private List<Object> incomeSources = List.of();
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "expenses", columnDefinition = "jsonb")
    private List<Object> expenses = List.of();
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "liabilities", columnDefinition = "jsonb")
    private List<Object> liabilities = List.of();
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "financial_assets", columnDefinition = "jsonb")
    private List<Object> financialAssets = List.of();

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
    public java.math.BigDecimal getExistingSavings() { return existingSavings; }
    public java.math.BigDecimal getSuggestedSavings() { return suggestedSavings; }
    public boolean isIncomeEstimated() { return incomeEstimated; }
    public boolean isExpensesEstimated() { return expensesEstimated; }
    public boolean isEmisEstimated() { return emisEstimated; }
    public String getIncomeRange() { return incomeRange; }
    public String getExpensesRange() { return expensesRange; }
    public String getEmisRange() { return emisRange; }
    public java.math.BigDecimal getExperienceYears() { return experienceYears; }
    public String getExperienceLevel() { return experienceLevel; }
    public Integer getCurrentStep() { return currentStep; }
    public String getFullName() { return fullName; }
    public String getAgeRange() { return ageRange; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getEmploymentStatus() { return employmentStatus; }
    public String getOccupation() { return occupation; }
    public Integer getHouseholdSize() { return householdSize; }
    public List<Object> getIncomeSources() { return incomeSources; }
    public List<Object> getExpenses() { return expenses; }
    public List<Object> getLiabilities() { return liabilities; }
    public List<Object> getFinancialAssets() { return financialAssets; }
    public void personal(Integer age, String country, Integer dependents) { this.age = age; this.country = country; this.dependents = dependents; touch(2); }
    public void income(java.math.BigDecimal income, java.math.BigDecimal expenses, java.math.BigDecimal emis, java.math.BigDecimal obligations) {
        this.monthlyIncome = income; this.monthlyExpenses = expenses; this.monthlyEmis = emis; this.obligations = obligations; touch(3);
    }
    public void incomeDetails(java.math.BigDecimal income, java.math.BigDecimal expenses, java.math.BigDecimal emis, java.math.BigDecimal obligations,
                              java.math.BigDecimal existingSavings, java.math.BigDecimal suggestedSavings,
                              Boolean incomeEstimated, Boolean expensesEstimated, Boolean emisEstimated,
                              String incomeRange, String expensesRange, String emisRange) {
        income(income, expenses, emis, obligations);
        this.existingSavings = existingSavings;
        this.suggestedSavings = suggestedSavings;
        this.incomeEstimated = Boolean.TRUE.equals(incomeEstimated);
        this.expensesEstimated = Boolean.TRUE.equals(expensesEstimated);
        this.emisEstimated = Boolean.TRUE.equals(emisEstimated);
        this.incomeRange = incomeRange;
        this.expensesRange = expensesRange;
        this.emisRange = emisRange;
        touch(3);
    }
    public void experience(java.math.BigDecimal years, String level) { this.experienceYears = years; this.experienceLevel = level; touch(5); }
    public void completeStep(int step) { touch(step); }
    public void personalProfile(com.finpilot.onboarding.dto.OnboardingDtos.PersonalProfile body) {
        this.fullName = body.fullName();
        this.dateOfBirth = body.dateOfBirth();
        this.country = body.country();
        this.employmentStatus = body.employmentStatus();
        this.occupation = body.occupation();
        this.dependents = body.dependents() == null ? 0 : body.dependents();
        this.age = body.dateOfBirth() == null ? null : java.time.Period.between(body.dateOfBirth(), LocalDate.now()).getYears();
        touch(2);
    }
    public void setIncomeSources(List<?> incomeSources) {
        this.incomeSources = incomeSources == null ? List.of() : incomeSources.stream().map(value -> (Object) value).toList();
    }
    public void setExpenses(List<?> expenses) {
        this.expenses = expenses == null ? List.of() : expenses.stream().map(value -> (Object) value).toList();
    }
    public void setLiabilities(List<?> liabilities) {
        this.liabilities = liabilities == null ? List.of() : liabilities.stream().map(value -> (Object) value).toList();
    }
    public void setFinancialAssets(List<?> financialAssets) {
        this.financialAssets = financialAssets == null ? List.of() : financialAssets.stream().map(value -> (Object) value).toList();
    }
    private void touch(int step) { this.currentStep = Math.max(this.currentStep, step); this.updatedAt = Instant.now(); }
}
