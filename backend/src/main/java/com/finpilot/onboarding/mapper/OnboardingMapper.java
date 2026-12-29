package com.finpilot.onboarding.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finpilot.onboarding.dto.OnboardingDtos;
import com.finpilot.onboarding.entity.EmploymentDetailsEntity;
import com.finpilot.onboarding.entity.FinancialPreferencesEntity;
import com.finpilot.onboarding.entity.FinancialProfileEntity;
import com.finpilot.onboarding.entity.RiskProfileEntity;
import com.finpilot.user.entity.UserEntity;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import java.util.Map;

@Component
public class OnboardingMapper {
    private final ObjectMapper objectMapper;

    public OnboardingMapper() {
        this(new ObjectMapper().findAndRegisterModules());
    }

    @Autowired
    public OnboardingMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public OnboardingDtos.Profile toProfile(UserEntity user, FinancialProfileEntity financial,
                                            EmploymentDetailsEntity employment, FinancialPreferencesEntity preferences,
                                            RiskProfileEntity risk) {
        return toProfile(user, financial, employment, preferences, risk, List.of());
    }
    public OnboardingDtos.Profile toProfile(UserEntity user, FinancialProfileEntity financial,
                                            EmploymentDetailsEntity employment, FinancialPreferencesEntity preferences,
                                            RiskProfileEntity risk, List<OnboardingDtos.IncomeSource> incomeSources) {
        OnboardingDtos.PersonalInfo personal = financial.getAge() == null ? null
                : new OnboardingDtos.PersonalInfo(financial.getAge(), financial.getCountry(), financial.getDependents());
        OnboardingDtos.Income income = financial.getMonthlyIncome() == null && financial.getMonthlyExpenses() == null && financial.getMonthlyEmis() == null ? null
                : new OnboardingDtos.Income(financial.getMonthlyIncome(), financial.getMonthlyExpenses(), financial.getMonthlyEmis(), financial.getObligations(),
                financial.getExistingSavings(), financial.getSuggestedSavings(), financial.isIncomeEstimated(), financial.isExpensesEstimated(), financial.isEmisEstimated(),
                financial.getIncomeRange(), financial.getExpensesRange(), financial.getEmisRange());
        OnboardingDtos.Employment employmentDto = employment == null ? null
                : new OnboardingDtos.Employment(employment.getEmploymentType(), employment.getIndustry(), employment.getYearsExperience());
        OnboardingDtos.Experience experience = financial.getExperienceYears() == null ? null
                : new OnboardingDtos.Experience(financial.getExperienceYears(), "");
        OnboardingDtos.Preferences prefs = preferences == null ? null
                : new OnboardingDtos.Preferences(preferences.getPrimaryGoal(), preferences.getCurrency(), preferences.isEmailNotifications(),
                preferences.getPriorities(), preferences.getTimeHorizon());
        OnboardingDtos.RiskResult riskDto = risk == null ? null
                : new OnboardingDtos.RiskResult(risk.getRiskScore(), risk.getRiskCategory(), financial.getExperienceLevel(), risk.getScoreBreakdown());
        OnboardingDtos.Goal goal = preferences == null || preferences.getGoalName() == null ? null
                : new OnboardingDtos.Goal(preferences.getGoalName(), preferences.getGoalCategory(), preferences.getGoalTargetAmount(),
                preferences.getGoalTargetDate(), preferences.getGoalMonthlyContribution(), preferences.getGoalCurrentSavings(), preferences.isGoalCompleted());
        OnboardingDtos.PersonalProfile personalProfile = new OnboardingDtos.PersonalProfile(
                financial.getFullName(), financial.getCountry(), financial.getDateOfBirth(),
                financial.getEmploymentStatus(), financial.getOccupation(), financial.getDependents());
        OnboardingDtos.FinancialPreferencesUpgrade internationalPreferences = preferences == null ? null
                : new OnboardingDtos.FinancialPreferencesUpgrade(preferences.getCountry(), preferences.getPrimaryCurrency(),
                preferences.getBaseCurrency(), preferences.getDisplayCurrency(), preferences.getPreferredLanguage(),
                preferences.getTimezone(), preferences.getDateFormat(), preferences.getNumberFormat(), preferences.getPriorities(),
                preferences.getMonthlySavingsTarget());
        OnboardingDtos.FinancialDetails details = new OnboardingDtos.FinancialDetails(
                personalProfile, internationalPreferences, incomeSources,
                toList(financial.getExpenses(), new TypeReference<>() {}),
                toList(financial.getLiabilities(), new TypeReference<>() {}),
                toList(financial.getFinancialAssets(), new TypeReference<>() {}),
                preferences == null ? List.of() : preferences.getPriorities(), financial.getCurrentStep());
        OnboardingDtos.RiskQuestionnaireAnswers riskAnswers = risk == null ? null
                : new OnboardingDtos.RiskQuestionnaireAnswers(
                number(risk.getAnswers().get("riskComfort")),
                number(risk.getAnswers().get("investmentHorizon")),
                string(risk.getAnswers().get("riskAnswer")));
        return new OnboardingDtos.Profile(new OnboardingDtos.Status(financial.getCurrentStep(), user.isOnboardingCompleted()),
                personal, income, employmentDto, experience, prefs, riskDto, goal, details, riskAnswers);
    }

    private <T> List<T> toList(List<Object> values, TypeReference<List<T>> type) {
        return values == null || values.isEmpty() ? List.of() : objectMapper.convertValue(values, type);
    }

    private Integer number(Object value) {
        return value instanceof Number number ? number.intValue() : null;
    }

    private String string(Object value) {
        return value instanceof String text ? text : null;
    }
}
