package com.finpilot.onboarding.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Past;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public final class OnboardingDtos {
    private OnboardingDtos() {}
    public record Status(int currentStep, boolean completed) {}
    public record PersonalInfo(@NotNull @Min(18) @Max(120) Integer age, @NotBlank @Size(max = 100) String country, @NotNull @Min(0) @Max(50) Integer dependents) {}
    public record PersonalProfile(@NotBlank @Size(max = 160) String fullName,
                                  @NotBlank @Size(max = 100) String country,
                                  @NotNull @Past LocalDate dateOfBirth,
                                  @NotBlank @Size(max = 40) String employmentStatus,
                                  @Size(max = 160) String occupation,
                                  @NotNull @Min(0) @Max(50) Integer dependents) {}
    public record IncomeSource(@Size(max = 160) String name, @NotBlank @Pattern(regexp = "^(Salary|Business Income|Freelancing / Contract Work|Rental Income|Investment Income|Interest Income|Pension / Retirement|Government Benefits|Other Income)$") @Size(max = 40) String category,
                               @NotNull @DecimalMin("0.0") @Digits(integer = 34, fraction = 4) BigDecimal amount,
                               @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency,
                               @NotBlank @Pattern(regexp = "^(Weekly|Biweekly|Twice a month|Monthly|Annually)$") @Size(max = 40) String frequency,
                               LocalDate nextPaymentDate, boolean mainIncome) {
        public IncomeSource(String name, String category, BigDecimal amount, String currency, String frequency, LocalDate nextPaymentDate) {
            this(name, category, amount, currency, frequency, nextPaymentDate, false);
        }
    }
    public record ExpenseItem(@NotBlank @Size(max = 160) String name,
                              @NotBlank @Pattern(regexp = "^(Rent/Home|Food|Transport|Bills|Education|Health|Entertainment|Other)$") @Size(max = 80) String category,
                              @NotNull @DecimalMin("0.0") BigDecimal amount,
                              @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency,
                              @NotBlank @Pattern(regexp = "^Monthly$") @Size(max = 40) String frequency) {}
    public record Liability(@NotBlank @Size(max = 160) String name, @NotBlank @Size(max = 80) String type,
                            @NotNull @DecimalMin("0.0") BigDecimal outstandingBalance,
                            @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency,
                            @DecimalMin("0.0") BigDecimal interestRate, @NotNull @DecimalMin("0.0") BigDecimal monthlyPayment,
                            @Min(0) @Max(600) Integer remainingMonths, @Size(max = 40) String paymentFrequency) {}
    public record FinancialAsset(@NotBlank @Size(max = 160) String name, @NotBlank @Size(max = 80) String category,
                                 @NotNull @DecimalMin("0.0") BigDecimal currentValue,
                                 @Pattern(regexp = "[A-Za-z]{3}") String currency, String assetType) {}
    public record FinancialPreferencesUpgrade(@Size(max = 100) String country,
                                              @Pattern(regexp = "[A-Za-z]{3}") String primaryCurrency,
                                              @Pattern(regexp = "[A-Za-z]{3}") String baseCurrency,
                                              @Pattern(regexp = "[A-Za-z]{3}") String displayCurrency,
                                              @Size(max = 40) String preferredLanguage, @Size(max = 80) String timezone,
                                              @Size(max = 40) String dateFormat, @Size(max = 40) String numberFormat,
                                              java.util.List<@Size(max = 40) String> priorities,
                                              @DecimalMin("0.0") @Digits(integer = 34, fraction = 4) BigDecimal monthlySavingsTarget) {
        public FinancialPreferencesUpgrade(String country, String primaryCurrency, String baseCurrency,
                                           String displayCurrency, String preferredLanguage, String timezone,
                                           String dateFormat, String numberFormat, java.util.List<String> priorities) {
            this(country, primaryCurrency, baseCurrency, displayCurrency, preferredLanguage, timezone,
                    dateFormat, numberFormat, priorities, null);
        }
    }
    public record FinancialDetails(PersonalProfile personal, FinancialPreferencesUpgrade preferences,
                                   @Valid java.util.List<@Valid IncomeSource> incomeSources,
                                   @Valid java.util.List<@Valid ExpenseItem> expenses,
                                   @Valid java.util.List<@Valid Liability> liabilities,
                                   @Valid java.util.List<@Valid FinancialAsset> assets,
                                   java.util.List<@Size(max = 40) String> priorities,
                                   @Min(0) @Max(8) Integer currentStep) {
        public FinancialDetails(PersonalProfile personal, FinancialPreferencesUpgrade preferences,
                                java.util.List<IncomeSource> incomeSources, java.util.List<ExpenseItem> expenses,
                                java.util.List<Liability> liabilities, java.util.List<FinancialAsset> assets,
                                java.util.List<String> priorities) {
            this(personal, preferences, incomeSources, expenses, liabilities, assets, priorities, null);
        }
    }
    public record Income(@DecimalMin("0.0") BigDecimal monthlyIncome, @DecimalMin("0.0") BigDecimal monthlyExpenses, @DecimalMin("0.0") BigDecimal monthlyEmis, @DecimalMin("0.0") BigDecimal obligations,
                         @DecimalMin("0.0") BigDecimal existingSavings, @DecimalMin("0.0") BigDecimal suggestedSavings,
                         Boolean incomeEstimated, Boolean expensesEstimated, Boolean emisEstimated,
                         @Size(max = 40) String incomeRange, @Size(max = 40) String expensesRange, @Size(max = 40) String emisRange) {
        public Income(BigDecimal monthlyIncome, BigDecimal monthlyExpenses, BigDecimal monthlyEmis, BigDecimal obligations) {
            this(monthlyIncome, monthlyExpenses, monthlyEmis, obligations, null, null, false, false, false, null, null, null);
        }
    }
    public record Employment(@NotBlank @Size(max = 80) String employmentType, @NotBlank @Size(max = 120) String industry, @NotNull @DecimalMin("0.0") BigDecimal yearsExperience) {}
    public record Experience(@NotNull @DecimalMin("0.0") BigDecimal experienceYears, @Size(max = 500) String investmentProducts) {}
    public record RiskQuestionnaire(@NotNull @Min(1) @Max(5) Integer riskComfort, @NotNull @Min(1) @Max(60) Integer investmentHorizon, @NotBlank @Pattern(regexp = "(?i)sell|wait|invest_more") String riskAnswer) {}
    public record RiskQuestionnaireAnswers(Integer riskComfort, Integer investmentHorizon, String riskAnswer) {}
    public record Preferences(@Size(max = 160) String primaryGoal, @Pattern(regexp = "(?i)[a-z]{3}") String currency, Boolean emailNotifications,
                              java.util.List<@Size(max = 40) String> priorities, @Size(max = 40) String timeHorizon) {
        public Preferences(String primaryGoal, String currency, Boolean emailNotifications) {
            this(primaryGoal, currency, emailNotifications, java.util.List.of(), null);
        }
    }
    public record Goal(@NotBlank @Size(max = 160) String name, @NotBlank @Size(max = 40) String category,
                       @NotNull @DecimalMin("0.0") BigDecimal targetAmount, @NotNull LocalDate targetDate,
                       @NotNull @DecimalMin("0.0") BigDecimal monthlyContribution,
                       @DecimalMin("0.0") BigDecimal currentSavings, boolean completed) {}
    public record GoalSuggestion(@DecimalMin("0.0") BigDecimal suggestedMonthlyContribution,
                                 @DecimalMin("0.0") BigDecimal monthlySurplus,
                                 BigDecimal smallerTarget, LocalDate laterDate, String message) {}
    public record RiskResult(int riskScore, String riskCategory, String experienceLevel, Map<String, Object> scoreBreakdown) {}
    public record Profile(Status status, PersonalInfo personalInfo, Income income, Employment employment, Experience experience,
                          Preferences preferences, RiskResult riskProfile, Goal goal, FinancialDetails financialDetails,
                          RiskQuestionnaireAnswers riskAnswers) {
        public Profile(Status status, PersonalInfo personalInfo, Income income, Employment employment, Experience experience,
                       Preferences preferences, RiskResult riskProfile, Goal goal, FinancialDetails financialDetails) {
            this(status, personalInfo, income, employment, experience, preferences, riskProfile, goal, financialDetails, null);
        }
        public Profile(Status status, PersonalInfo personalInfo, Income income, Employment employment, Experience experience,
                       Preferences preferences, RiskResult riskProfile, Goal goal) {
            this(status, personalInfo, income, employment, experience, preferences, riskProfile, goal, null, null);
        }
    }
}
