package com.finpilot.onboarding.service;

import com.finpilot.onboarding.dto.OnboardingDtos;
import com.finpilot.onboarding.entity.EmploymentDetailsEntity;
import com.finpilot.onboarding.entity.FinancialPreferencesEntity;
import com.finpilot.onboarding.entity.FinancialProfileEntity;
import com.finpilot.onboarding.entity.RiskProfileEntity;
import com.finpilot.onboarding.repository.EmploymentDetailsRepository;
import com.finpilot.onboarding.repository.FinancialPreferencesRepository;
import com.finpilot.onboarding.repository.FinancialProfileRepository;
import com.finpilot.onboarding.repository.RiskProfileRepository;
import com.finpilot.onboarding.mapper.OnboardingMapper;
import com.finpilot.user.entity.UserEntity;
import com.finpilot.user.repository.UserRepository;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OnboardingService {
    private final UserRepository users;
    private final FinancialProfileRepository financial;
    private final EmploymentDetailsRepository employment;
    private final FinancialPreferencesRepository preferences;
    private final RiskProfileRepository risks;
    private final RiskProfilingEngine riskEngine;
    private final OnboardingMapper mapper;

    public OnboardingService(UserRepository users, FinancialProfileRepository financial, EmploymentDetailsRepository employment,
                             FinancialPreferencesRepository preferences, RiskProfileRepository risks, RiskProfilingEngine riskEngine,
                             OnboardingMapper mapper) {
        this.users = users; this.financial = financial; this.employment = employment; this.preferences = preferences; this.risks = risks; this.riskEngine = riskEngine; this.mapper = mapper;
    }

    public OnboardingDtos.Status status(String email) {
        UserEntity user = requireUser(email);
        return new OnboardingDtos.Status(financial.findById(user.getId()).map(FinancialProfileEntity::getCurrentStep).orElse(0), user.isOnboardingCompleted());
    }

    @Transactional
    public void personal(String email, OnboardingDtos.PersonalInfo body) {
        FinancialProfileEntity profile = getFinancial(email); profile.personal(body.age(), body.country().trim(), body.dependents()); financial.save(profile);
    }

    @Transactional
    public void income(String email, OnboardingDtos.Income body) {
        FinancialProfileEntity profile = getFinancial(email);
        profile.income(body.monthlyIncome(), body.monthlyExpenses(), body.monthlyEmis(), body.obligations()); financial.save(profile);
    }

    @Transactional
    public void employment(String email, OnboardingDtos.Employment body) {
        var user = requireUser(email);
        EmploymentDetailsEntity record = employment.findById(user.getId()).orElseGet(() -> new EmploymentDetailsEntity(user.getId()));
        record.update(body.employmentType().trim(), body.industry().trim(), body.yearsExperience()); employment.save(record);
        FinancialProfileEntity profile = getFinancial(email); profile.completeStep(4); financial.save(profile);
    }

    @Transactional
    public void experience(String email, OnboardingDtos.Experience body) {
        BigDecimal years = body.experienceYears();
        String level = years.compareTo(BigDecimal.valueOf(2)) < 0 ? "Beginner" : years.compareTo(BigDecimal.valueOf(7)) < 0 ? "Intermediate" : "Advanced";
        FinancialProfileEntity profile = getFinancial(email); profile.experience(years, level); financial.save(profile);
    }

    @Transactional
    public OnboardingDtos.RiskResult risk(String email, OnboardingDtos.RiskQuestionnaire body) {
        var user = requireUser(email);
        OnboardingDtos.RiskResult result = riskEngine.score(body);
        Map<String, Object> answers = Map.of("riskComfort", body.riskComfort(), "investmentHorizon", body.investmentHorizon(), "riskAnswer", body.riskAnswer().toLowerCase());
        RiskProfileEntity risk = risks.findById(user.getId()).orElseGet(() -> new RiskProfileEntity(user.getId()));
        risk.update(result.riskScore(), result.riskCategory(), answers, result.scoreBreakdown()); risks.save(risk);
        FinancialProfileEntity profile = getFinancial(email); profile.completeStep(6); financial.save(profile);
        return result;
    }

    @Transactional
    public void preferences(String email, OnboardingDtos.Preferences body) {
        var user = requireUser(email);
        FinancialPreferencesEntity record = preferences.findById(user.getId()).orElseGet(() -> new FinancialPreferencesEntity(user.getId()));
        record.update(body.primaryGoal().trim(), body.currency(), body.emailNotifications()); preferences.save(record);
        FinancialProfileEntity profile = getFinancial(email); profile.completeStep(7); financial.save(profile);
    }

    @Transactional
    public OnboardingDtos.Profile profile(String email) {
        UserEntity user = requireUser(email);
        var financialProfile = financial.findById(user.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Onboarding profile not found"));
        var employmentRecord = employment.findById(user.getId()).orElse(null);
        var preferenceRecord = preferences.findById(user.getId()).orElse(null);
        var risk = risks.findById(user.getId()).orElse(null);
        return mapper.toProfile(user, financialProfile, employmentRecord, preferenceRecord, risk);
    }

    @Transactional
    public OnboardingDtos.RiskResult complete(String email) {
        UserEntity user = requireUser(email);
        FinancialProfileEntity financialProfile = financial.findById(user.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complete your financial profile first"));
        if (financialProfile.getAge() == null || financialProfile.getMonthlyIncome() == null || financialProfile.getExperienceYears() == null
                || !employment.existsById(user.getId()) || !preferences.existsById(user.getId()) || !risks.existsById(user.getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complete every onboarding step before continuing");
        user.setOnboardingCompleted(true);
        financialProfile.completeStep(8);
        RiskProfileEntity risk = risks.findById(user.getId()).orElseThrow();
        return new OnboardingDtos.RiskResult(risk.getRiskScore(), risk.getRiskCategory(), financialProfile.getExperienceLevel(), risk.getScoreBreakdown());
    }

    private UserEntity requireUser(String email) {
        return users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
    private FinancialProfileEntity getFinancial(String email) {
        var id = requireUser(email).getId();
        return financial.findById(id).orElseGet(() -> new FinancialProfileEntity(id));
    }
}
