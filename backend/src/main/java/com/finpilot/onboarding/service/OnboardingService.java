package com.finpilot.onboarding.service;

import com.finpilot.onboarding.dto.OnboardingDtos;
import com.finpilot.goals.service.GoalService;
import com.finpilot.onboarding.entity.EmploymentDetailsEntity;
import com.finpilot.onboarding.entity.FinancialPreferencesEntity;
import com.finpilot.onboarding.entity.FinancialProfileEntity;
import com.finpilot.onboarding.entity.IncomeSourceEntity;
import com.finpilot.onboarding.entity.RiskProfileEntity;
import com.finpilot.onboarding.repository.EmploymentDetailsRepository;
import com.finpilot.onboarding.repository.FinancialPreferencesRepository;
import com.finpilot.onboarding.repository.FinancialProfileRepository;
import com.finpilot.onboarding.repository.RiskProfileRepository;
import com.finpilot.onboarding.repository.IncomeSourceRepository;
import com.finpilot.onboarding.mapper.OnboardingMapper;
import com.finpilot.user.entity.UserEntity;
import com.finpilot.user.entity.UserProfileEntity;
import com.finpilot.user.repository.UserProfileRepository;
import com.finpilot.user.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class OnboardingService {
    private final UserRepository users;
    private final FinancialProfileRepository financial;
    private final EmploymentDetailsRepository employment;
    private final FinancialPreferencesRepository preferences;
    private final RiskProfileRepository risks;
    private final IncomeSourceRepository incomeSources;
    private final RiskProfilingEngine riskEngine;
    private final OnboardingMapper mapper;
    private final GoalService goals;
    private final UserProfileRepository userProfiles;

    @Autowired
    public OnboardingService(UserRepository users, FinancialProfileRepository financial, EmploymentDetailsRepository employment,
                             FinancialPreferencesRepository preferences, RiskProfileRepository risks, RiskProfilingEngine riskEngine,
                             OnboardingMapper mapper, IncomeSourceRepository incomeSources, GoalService goals,
                             UserProfileRepository userProfiles) {
        this.users = users; this.financial = financial; this.employment = employment; this.preferences = preferences;
        this.risks = risks; this.riskEngine = riskEngine; this.mapper = mapper;
        this.incomeSources = incomeSources; this.goals = goals; this.userProfiles = userProfiles;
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
    public void personalProfile(String email, OnboardingDtos.PersonalProfile body) {
        if (body.dateOfBirth() == null || body.dateOfBirth().isAfter(LocalDate.now().minusYears(18))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You must be at least 18 years old");
        }
        FinancialProfileEntity profile = getFinancial(email);
        profile.personalProfile(body);
        financial.save(profile);
    }
    @Transactional
    public void financialPreferences(String email, OnboardingDtos.FinancialPreferencesUpgrade body) {
        var user = requireUser(email);
        FinancialPreferencesEntity record = preferences.findById(user.getId()).orElseGet(() -> new FinancialPreferencesEntity(user.getId()));
        record.updateInternationalPreferences(body);
        preferences.save(record);
        syncProfileCurrency(user.getId(), body.displayCurrency() != null ? body.displayCurrency()
                : body.baseCurrency() != null ? body.baseCurrency() : body.primaryCurrency());
        if (body.country() != null || body.primaryCurrency() != null || body.baseCurrency() != null) {
            FinancialProfileEntity profile = getFinancial(email);
            profile.completeStep(3);
            financial.save(profile);
        }
    }
    @Transactional
    public void financialDetails(String email, OnboardingDtos.FinancialDetails body) {
        FinancialProfileEntity profile = getFinancial(email);
        profile.setIncomeSources(body.incomeSources() == null ? List.of() : List.copyOf(body.incomeSources()));
        profile.setExpenses(body.expenses() == null ? List.of() : List.copyOf(body.expenses()));
        profile.setLiabilities(body.liabilities() == null ? List.of() : List.copyOf(body.liabilities()));
        profile.setFinancialAssets(body.assets() == null ? List.of() : List.copyOf(body.assets()));
        replaceIncomeSources(email, body.incomeSources());
        BigDecimal monthlyIncome = sumMonthly(email, body.incomeSources());
        BigDecimal monthlyExpenses = sumMonthlyExpenses(body.expenses());
        BigDecimal monthlyDebt = body.liabilities() == null ? BigDecimal.ZERO :
                body.liabilities().stream().map(value -> monthlyAmount(value.monthlyPayment(), value.paymentFrequency()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal savings = body.assets() == null ? BigDecimal.ZERO :
                body.assets().stream().filter(value -> value.assetType() == null || value.assetType().equalsIgnoreCase("SAVINGS"))
                        .map(OnboardingDtos.FinancialAsset::currentValue).reduce(BigDecimal.ZERO, BigDecimal::add);
        profile.incomeDetails(monthlyIncome, monthlyExpenses, monthlyDebt, monthlyDebt, savings, null,
                false, false, false, null, null, null);
        profile.completeStep(body.currentStep() == null ? 7 : body.currentStep());
        financial.save(profile);
    }

    @Transactional
    public void income(String email, OnboardingDtos.Income body) {
        FinancialProfileEntity profile = getFinancial(email);
        profile.incomeDetails(body.monthlyIncome(), body.monthlyExpenses(), body.monthlyEmis(), body.obligations(),
                body.existingSavings(), body.suggestedSavings(), body.incomeEstimated(), body.expensesEstimated(), body.emisEstimated(),
                body.incomeRange(), body.expensesRange(), body.emisRange());
        financial.save(profile);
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
        String goal = body.primaryGoal() == null ? "Financial clarity" : body.primaryGoal().trim();
        record.updateGuided(goal, body.currency(), body.emailNotifications(), body.priorities(), body.timeHorizon());
        record.updateDisplayCurrency(body.currency());
        preferences.save(record);
        syncProfileCurrency(user.getId(), body.currency());
        FinancialProfileEntity profile = getFinancial(email); profile.completeStep(8); financial.save(profile);
    }

    @Transactional
    public OnboardingDtos.Profile profile(String email) {
        UserEntity user = requireUser(email);
        var financialProfile = financial.findById(user.getId()).orElseGet(() -> new FinancialProfileEntity(user.getId()));
        var employmentRecord = employment.findById(user.getId()).orElse(null);
        var preferenceRecord = preferences.findById(user.getId()).orElse(null);
        var risk = risks.findById(user.getId()).orElse(null);
        java.util.List<OnboardingDtos.IncomeSource> savedIncomeSources = incomeSources == null
                ? List.of()
                : incomeSources.findByUserIdOrderByUpdatedAtAsc(user.getId()).stream().map(IncomeSourceEntity::toDto).toList();
        OnboardingDtos.Profile profile = mapper.toProfile(user, financialProfile, employmentRecord,
                preferenceRecord, risk, savedIncomeSources);
        return new OnboardingDtos.Profile(profile.status(), profile.personalInfo(), profile.income(),
                profile.employment(), profile.experience(), profile.preferences(), profile.riskProfile(),
                goals.onboardingGoal(user.getId()), profile.financialDetails(), profile.riskAnswers());
    }

    @Transactional
    public void goal(String email, OnboardingDtos.Goal body) {
        var user = requireUser(email);
        var record = preferences.findById(user.getId()).orElseGet(() -> new FinancialPreferencesEntity(user.getId()));
        record.updateGoal(body.name().trim(), body.category().trim(), body.targetAmount(),
                body.targetDate(), body.monthlyContribution(),
                body.currentSavings() == null ? BigDecimal.ZERO : body.currentSavings(), body.completed());
        preferences.save(record);
        goals.saveOnboardingGoal(user.getId(), body);
    }

    public OnboardingDtos.GoalSuggestion goalSuggestion(String email, OnboardingDtos.Goal body) {
        var user = requireUser(email);
        var financial = this.financial.findById(user.getId()).orElseGet(() -> new FinancialProfileEntity(user.getId()));
        BigDecimal income = financial.getMonthlyIncome() == null ? BigDecimal.ZERO : financial.getMonthlyIncome();
        BigDecimal expenses = financial.getMonthlyExpenses() == null ? BigDecimal.ZERO : financial.getMonthlyExpenses();
        BigDecimal emis = financial.getMonthlyEmis() == null ? BigDecimal.ZERO : financial.getMonthlyEmis();
        BigDecimal obligations = financial.getObligations() == null ? BigDecimal.ZERO : financial.getObligations();
        BigDecimal surplus = income.subtract(expenses).subtract(emis).subtract(obligations);
        if (surplus.compareTo(BigDecimal.ZERO) < 0) surplus = BigDecimal.ZERO;

        LocalDate today = LocalDate.now();
        long months = body.targetDate().isAfter(today)
                ? ChronoUnit.MONTHS.between(today.withDayOfMonth(1), body.targetDate().withDayOfMonth(1)) : 0;
        if (months < 1 && body.targetDate().isAfter(today)) months = 1;
        BigDecimal current = body.currentSavings() == null ? BigDecimal.ZERO : body.currentSavings();
        BigDecimal remaining = body.targetAmount().subtract(current).max(BigDecimal.ZERO);
        BigDecimal suggested = months > 0
                ? remaining.divide(BigDecimal.valueOf(months), RoundingMode.CEILING)
                : remaining;
        BigDecimal smallerTarget = body.completed() ? BigDecimal.ZERO
                : surplus.multiply(BigDecimal.valueOf(Math.max(months, 1))).add(current);
        LocalDate laterDate = today.plusMonths(Math.max(1, months));
        if (suggested.compareTo(surplus) > 0 && surplus.compareTo(BigDecimal.ZERO) > 0) {
            long neededMonths = remaining.divide(surplus, RoundingMode.CEILING).longValue();
            laterDate = today.plusMonths(Math.max(1, neededMonths));
        }
        String message = body.completed() ? "This goal is complete."
                : body.targetDate().isBefore(today) ? "The target date has passed. Choose a later date or smaller target."
                : surplus.compareTo(BigDecimal.ZERO) <= 0 ? "No positive surplus is available. Enter a contribution manually or review your monthly amounts."
                : suggested.compareTo(surplus) > 0 ? "The suggested contribution is above your estimated monthly surplus."
                : "This estimate fits within your estimated monthly surplus.";
        return new OnboardingDtos.GoalSuggestion(suggested, surplus, smallerTarget, laterDate, message);
    }

    @Transactional
    public OnboardingDtos.RiskResult complete(String email) {
        UserEntity user = requireUser(email);
        FinancialProfileEntity financialProfile = financial.findById(user.getId()).orElseGet(() -> new FinancialProfileEntity(user.getId()));
        user.setOnboardingCompleted(true);
        financialProfile.completeStep(8);
        financial.save(financialProfile);
        RiskProfileEntity risk = risks.findById(user.getId()).orElse(null);
        return risk == null
                ? new OnboardingDtos.RiskResult(0, "Not assessed", financialProfile.getExperienceLevel(), Map.of())
                : new OnboardingDtos.RiskResult(risk.getRiskScore(), risk.getRiskCategory(), financialProfile.getExperienceLevel(), risk.getScoreBreakdown());
    }

    @Transactional
    public java.util.List<OnboardingDtos.IncomeSource> incomeSources(String email) {
        UserEntity user = requireUser(email);
        if (incomeSources == null) return List.of();
        return incomeSources.findByUserIdOrderByUpdatedAtAsc(user.getId()).stream()
                .map(IncomeSourceEntity::toDto).toList();
    }

    @Transactional
    public OnboardingDtos.IncomeSource createIncomeSource(String email, OnboardingDtos.IncomeSource body) {
        UserEntity user = requireUser(email);
        if (incomeSources == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Income source persistence is unavailable");
        IncomeSourceEntity record = new IncomeSourceEntity(user.getId());
        applyIncomeSource(record, body);
        if (body.mainIncome()) clearMainIncome(user.getId());
        return incomeSources.save(record).toDto();
    }

    @Transactional
    public OnboardingDtos.IncomeSource updateIncomeSource(String email, java.util.UUID id, OnboardingDtos.IncomeSource body) {
        UserEntity user = requireUser(email);
        if (incomeSources == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Income source persistence is unavailable");
        IncomeSourceEntity record = incomeSources.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Income source not found"));
        if (body.mainIncome()) clearMainIncome(user.getId());
        applyIncomeSource(record, body);
        return incomeSources.save(record).toDto();
    }

    @Transactional
    public void deleteIncomeSource(String email, java.util.UUID id) {
        UserEntity user = requireUser(email);
        if (incomeSources == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Income source persistence is unavailable");
        IncomeSourceEntity record = incomeSources.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Income source not found"));
        incomeSources.delete(record);
    }

    private void replaceIncomeSources(String email, java.util.List<OnboardingDtos.IncomeSource> sources) {
        if (incomeSources == null) return;
        UserEntity user = requireUser(email);
        incomeSources.deleteByUserId(user.getId());
        if (sources == null || sources.isEmpty()) return;
        boolean hasMain = false;
        for (OnboardingDtos.IncomeSource source : sources) {
            IncomeSourceEntity record = new IncomeSourceEntity(user.getId());
            applyIncomeSource(record, source, source.mainIncome() && !hasMain);
            if (source.mainIncome()) hasMain = true;
            incomeSources.save(record);
        }
    }

    private void applyIncomeSource(IncomeSourceEntity record, OnboardingDtos.IncomeSource source) {
        applyIncomeSource(record, source, source.mainIncome());
    }

    private void applyIncomeSource(IncomeSourceEntity record, OnboardingDtos.IncomeSource source, boolean mainIncome) {
        String category = normalizeIncomeType(source.category());
        String name = source.name() == null || source.name().trim().isEmpty() ? category : source.name().trim();
        record.update(name, category, source.amount(),
                source.currency() == null ? "INR" : source.currency().toUpperCase(), source.frequency(),
                source.nextPaymentDate(), mainIncome, null, null, null, null, null, null);
    }

    private String normalizeIncomeType(String category) {
        if (category == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Income type is required");
        String value = category.trim();
        if (value.contains("Salary") || value.contains("Employment") || value.contains("Part-time")) return "Salary";
        if (value.contains("Business") || value.contains("Self-employed")) return "Business Income";
        if (value.contains("Freelancing") || value.contains("Consulting")) return "Freelancing / Contract Work";
        if (value.contains("Rental")) return "Rental Income";
        if (value.contains("Dividend") || value.contains("Investment")) return "Investment Income";
        if (value.contains("Interest")) return "Interest Income";
        if (value.contains("Pension") || value.contains("Retirement")) return "Pension / Retirement";
        if (value.contains("Government")) return "Government Benefits";
        if (value.equals("Other Income")) return "Other Income";
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a valid income type");
    }

    private void clearMainIncome(UUID userId) {
        incomeSources.findByUserIdOrderByUpdatedAtAsc(userId).forEach(record -> {
            if (record.toDto().mainIncome()) {
                OnboardingDtos.IncomeSource source = record.toDto();
                record.update(source.name(), source.category(), source.amount(), source.currency(), source.frequency(),
                        source.nextPaymentDate(), false, null, null, null, null, null, null);
                incomeSources.save(record);
            }
        });
    }

    private UserEntity requireUser(String email) {
        return users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
    private void syncProfileCurrency(UUID userId, String currency) {
        if (currency == null || currency.isBlank()) return;
        UserProfileEntity profile = userProfiles.findById(userId).orElseGet(() -> new UserProfileEntity(userId));
        profile.updateSettings(currency, null);
        userProfiles.save(profile);
    }
    private FinancialProfileEntity getFinancial(String email) {
        var id = requireUser(email).getId();
        return financial.findById(id).orElseGet(() -> new FinancialProfileEntity(id));
    }
    private BigDecimal sumMonthly(String email, List<OnboardingDtos.IncomeSource> sources) {
        if (sources == null) return BigDecimal.ZERO;
        UserEntity user = requireUser(email);
        FinancialPreferencesEntity prefs = preferences.findById(user.getId()).orElse(null);
        String base = prefs == null || prefs.getBaseCurrency() == null ? null : prefs.getBaseCurrency();
        if (sources.isEmpty()) return BigDecimal.ZERO;
        if (sources.stream().anyMatch(source -> source.currency() == null
                || (base != null && !source.currency().equalsIgnoreCase(base)))) return BigDecimal.ZERO;
        return sources.stream()
                .map(source -> monthlyAmount(source.amount(), source.frequency()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    private BigDecimal sumMonthlyExpenses(List<OnboardingDtos.ExpenseItem> expenses) {
        if (expenses == null) return BigDecimal.ZERO;
        return expenses.stream()
                .map(expense -> monthlyAmount(expense.amount(), expense.frequency()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    private BigDecimal monthlyAmount(BigDecimal amount, String frequency) {
        if (amount == null) return BigDecimal.ZERO;
        String value = frequency == null ? "Monthly" : frequency.toLowerCase();
        BigDecimal result;
        if (value.contains("biweekly") || value.contains("two weeks")) result = amount.multiply(BigDecimal.valueOf(26)).divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
        else if (value.contains("week")) result = amount.multiply(BigDecimal.valueOf(52)).divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
        else if (value.contains("twice")) result = amount.multiply(BigDecimal.valueOf(2));
        else if (value.contains("annual") || value.contains("year")) result = amount.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
        else result = amount;
        return result;
    }
}
