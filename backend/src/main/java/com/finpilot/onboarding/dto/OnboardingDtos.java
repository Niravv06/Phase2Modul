package com.finpilot.onboarding.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Map;

public final class OnboardingDtos {
    private OnboardingDtos() {}
    public record Status(int currentStep, boolean completed) {}
    public record PersonalInfo(@NotNull @Min(18) @Max(120) Integer age, @NotBlank @Size(max = 100) String country, @NotNull @Min(0) @Max(50) Integer dependents) {}
    public record Income(@NotNull @DecimalMin("0.0") BigDecimal monthlyIncome, @NotNull @DecimalMin("0.0") BigDecimal monthlyExpenses, @NotNull @DecimalMin("0.0") BigDecimal monthlyEmis, @DecimalMin("0.0") BigDecimal obligations) {}
    public record Employment(@NotBlank @Size(max = 80) String employmentType, @NotBlank @Size(max = 120) String industry, @NotNull @DecimalMin("0.0") BigDecimal yearsExperience) {}
    public record Experience(@NotNull @DecimalMin("0.0") BigDecimal experienceYears, @Size(max = 500) String investmentProducts) {}
    public record RiskQuestionnaire(@NotNull @Min(1) @Max(5) Integer riskComfort, @NotNull @Min(1) @Max(60) Integer investmentHorizon, @NotBlank @Pattern(regexp = "(?i)sell|wait|invest_more") String riskAnswer) {}
    public record Preferences(@NotBlank @Size(max = 160) String primaryGoal, @Pattern(regexp = "(?i)[a-z]{3}") String currency, Boolean emailNotifications) {}
    public record RiskResult(int riskScore, String riskCategory, String experienceLevel, Map<String, Object> scoreBreakdown) {}
    public record Profile(Status status, PersonalInfo personalInfo, Income income, Employment employment, Experience experience, Preferences preferences, RiskResult riskProfile) {}
}
