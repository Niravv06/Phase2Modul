package com.finpilot.onboarding.mapper;

import com.finpilot.onboarding.dto.OnboardingDtos;
import com.finpilot.onboarding.entity.EmploymentDetailsEntity;
import com.finpilot.onboarding.entity.FinancialPreferencesEntity;
import com.finpilot.onboarding.entity.FinancialProfileEntity;
import com.finpilot.onboarding.entity.RiskProfileEntity;
import com.finpilot.user.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class OnboardingMapper {
    public OnboardingDtos.Profile toProfile(UserEntity user, FinancialProfileEntity financial,
                                            EmploymentDetailsEntity employment, FinancialPreferencesEntity preferences,
                                            RiskProfileEntity risk) {
        OnboardingDtos.PersonalInfo personal = financial.getAge() == null ? null
                : new OnboardingDtos.PersonalInfo(financial.getAge(), financial.getCountry(), financial.getDependents());
        OnboardingDtos.Income income = financial.getMonthlyIncome() == null ? null
                : new OnboardingDtos.Income(financial.getMonthlyIncome(), financial.getMonthlyExpenses(), financial.getMonthlyEmis(), financial.getObligations());
        OnboardingDtos.Employment employmentDto = employment == null ? null
                : new OnboardingDtos.Employment(employment.getEmploymentType(), employment.getIndustry(), employment.getYearsExperience());
        OnboardingDtos.Experience experience = financial.getExperienceYears() == null ? null
                : new OnboardingDtos.Experience(financial.getExperienceYears(), "");
        OnboardingDtos.Preferences prefs = preferences == null ? null
                : new OnboardingDtos.Preferences(preferences.getPrimaryGoal(), preferences.getCurrency(), preferences.isEmailNotifications());
        OnboardingDtos.RiskResult riskDto = risk == null ? null
                : new OnboardingDtos.RiskResult(risk.getRiskScore(), risk.getRiskCategory(), financial.getExperienceLevel(), risk.getScoreBreakdown());
        return new OnboardingDtos.Profile(new OnboardingDtos.Status(financial.getCurrentStep(), user.isOnboardingCompleted()),
                personal, income, employmentDto, experience, prefs, riskDto);
    }
}
