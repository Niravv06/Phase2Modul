package com.finpilot.onboarding.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.finpilot.goals.service.GoalService;
import com.finpilot.onboarding.dto.OnboardingDtos;
import com.finpilot.onboarding.entity.FinancialPreferencesEntity;
import com.finpilot.onboarding.entity.FinancialProfileEntity;
import com.finpilot.onboarding.mapper.OnboardingMapper;
import com.finpilot.onboarding.repository.IncomeSourceRepository;
import com.finpilot.onboarding.repository.EmploymentDetailsRepository;
import com.finpilot.onboarding.repository.FinancialPreferencesRepository;
import com.finpilot.onboarding.repository.FinancialProfileRepository;
import com.finpilot.onboarding.repository.RiskProfileRepository;
import com.finpilot.user.entity.UserEntity;
import com.finpilot.user.repository.UserProfileRepository;
import com.finpilot.user.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class OnboardingServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final FinancialProfileRepository financial = mock(FinancialProfileRepository.class);
    private final EmploymentDetailsRepository employment = mock(EmploymentDetailsRepository.class);
    private final FinancialPreferencesRepository preferences = mock(FinancialPreferencesRepository.class);
    private final RiskProfileRepository risks = mock(RiskProfileRepository.class);
    private final RiskProfilingEngine riskEngine = new RiskProfilingEngine(0.4, 0.3, 0.3, 35, 65);
    private final OnboardingMapper mapper = new OnboardingMapper();
    private final GoalService goals = mock(GoalService.class);
    private final UserProfileRepository userProfiles = mock(UserProfileRepository.class);
    private final OnboardingService service = new OnboardingService(users, financial, employment, preferences, risks,
            riskEngine, mapper, null, goals, userProfiles);

    @Test
    void completesFirstTimeProfileWhenOptionalRiskAnswersAreSkipped() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        FinancialProfileEntity profile = new FinancialProfileEntity(user.getId());
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        when(financial.findById(user.getId())).thenReturn(Optional.of(profile));
        when(risks.findById(user.getId())).thenReturn(Optional.empty());

        OnboardingDtos.RiskResult result = service.complete("person@example.com");

        assertEquals("Not assessed", result.riskCategory());
        assertEquals(true, user.isOnboardingCompleted());
        verify(financial).save(profile);
    }

    @Test
    void editsAndRestoresGuidedIncomeAndSavingsValues() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        FinancialProfileEntity profile = new FinancialProfileEntity(user.getId());
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        when(financial.findById(user.getId())).thenReturn(Optional.of(profile));

        service.income("person@example.com", new OnboardingDtos.Income(
                BigDecimal.valueOf(5000), BigDecimal.valueOf(3500), BigDecimal.valueOf(500), BigDecimal.ZERO,
                BigDecimal.valueOf(12000), BigDecimal.valueOf(500), true, true, false,
                "5,000–10,000", "2,500–5,000", null));

        assertEquals(BigDecimal.valueOf(5000), profile.getMonthlyIncome());
        assertEquals(BigDecimal.valueOf(12000), profile.getExistingSavings());
        assertEquals(BigDecimal.valueOf(500), profile.getSuggestedSavings());
        verify(financial).save(profile);
    }

    @Test
    void savesPrioritiesForReturningProfileWithoutRestarting() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        when(financial.findById(user.getId())).thenReturn(Optional.of(new FinancialProfileEntity(user.getId())));

        service.preferences("person@example.com", new OnboardingDtos.Preferences(
                "Emergency fund", "INR", true, List.of("Emergency fund", "Retirement"), "Long term"));

        verify(preferences).save(argThat(record -> "INR".equals(record.getDisplayCurrency())));
        verify(financial).save(any());
        verify(userProfiles).save(argThat(profile -> "INR".equals(profile.getCurrency())));
    }

    @Test
    void savesOnboardingGoalToTheSharedGoalsStore() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        OnboardingDtos.Goal goal = new OnboardingDtos.Goal("Japan trip", "Travel",
                BigDecimal.valueOf(3000), LocalDate.now().plusMonths(8),
                BigDecimal.valueOf(375), BigDecimal.valueOf(375), false);
        when(users.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(preferences.findById(user.getId())).thenReturn(Optional.empty());

        service.goal(user.getEmail(), goal);

        verify(goals).saveOnboardingGoal(user.getId(), goal);
    }

    @Test
    void restoresOnboardingGoalFromTheSharedGoalsStore() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        FinancialProfileEntity profile = new FinancialProfileEntity(user.getId());
        OnboardingDtos.Goal sharedGoal = new OnboardingDtos.Goal("Japan trip", "Travel",
                BigDecimal.valueOf(3000), LocalDate.now().plusMonths(8),
                BigDecimal.valueOf(250), BigDecimal.valueOf(500), false);
        when(users.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(financial.findById(user.getId())).thenReturn(Optional.of(profile));
        when(employment.findById(user.getId())).thenReturn(Optional.empty());
        when(preferences.findById(user.getId())).thenReturn(Optional.empty());
        when(risks.findById(user.getId())).thenReturn(Optional.empty());
        when(goals.onboardingGoal(user.getId())).thenReturn(sharedGoal);

        OnboardingDtos.Profile restored = service.profile(user.getEmail());

        assertEquals(sharedGoal, restored.goal());
    }

    @Test
    void handlesMissingFinancialDataAndManualContribution() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        when(financial.findById(user.getId())).thenReturn(Optional.of(new FinancialProfileEntity(user.getId())));

        OnboardingDtos.GoalSuggestion suggestion = service.goalSuggestion("person@example.com",
                new OnboardingDtos.Goal("Custom", "Custom", BigDecimal.valueOf(1000), LocalDate.now().plusMonths(6),
                        BigDecimal.ZERO, BigDecimal.ZERO, false));

        assertEquals(BigDecimal.ZERO, suggestion.monthlySurplus());
        assertTrue(suggestion.message().contains("No positive surplus"));
    }

    @Test
    void warnsForNegativeSurplusAndOverdueOrCompletedGoals() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        FinancialProfileEntity profile = new FinancialProfileEntity(user.getId());
        profile.incomeDetails(BigDecimal.valueOf(1000), BigDecimal.valueOf(1500), BigDecimal.valueOf(100), BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, false, false, false, null, null, null);
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        when(financial.findById(user.getId())).thenReturn(Optional.of(profile));

        OnboardingDtos.GoalSuggestion overdue = service.goalSuggestion("person@example.com",
                new OnboardingDtos.Goal("Travel", "Travel", BigDecimal.valueOf(3000), LocalDate.now().minusDays(1),
                        BigDecimal.ZERO, BigDecimal.ZERO, false));
        OnboardingDtos.GoalSuggestion completed = service.goalSuggestion("person@example.com",
                new OnboardingDtos.Goal("Laptop", "Laptop", BigDecimal.valueOf(1800), LocalDate.now().plusMonths(6),
                        BigDecimal.valueOf(1800), BigDecimal.valueOf(1800), true));

        assertEquals(BigDecimal.ZERO, overdue.monthlySurplus());
        assertTrue(overdue.message().contains("target date has passed"));
        assertTrue(completed.message().contains("complete"));
    }

    @Test
    void usesIncomeTypeAsNameAndSupportsHighIncomeAmounts() {
        IncomeSourceRepository incomeSourceRepository = mock(IncomeSourceRepository.class);
        OnboardingService incomeService = new OnboardingService(users, financial, employment, preferences, risks,
                riskEngine, mapper, incomeSourceRepository, goals, userProfiles);
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        when(incomeSourceRepository.findByUserIdOrderByUpdatedAtAsc(user.getId())).thenReturn(List.of());
        when(incomeSourceRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        OnboardingDtos.IncomeSource source = new OnboardingDtos.IncomeSource(
                null, "Business Income", new BigDecimal("300000"), "INR", "Monthly", null, true);

        OnboardingDtos.IncomeSource saved = incomeService.createIncomeSource("person@example.com", source);

        assertEquals("Business Income", saved.name());
        assertEquals(new BigDecimal("300000"), saved.amount());
    }

    @Test
    void rejectsPersonalProfilesForUsersUnderEighteen() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));

        assertThrows(ResponseStatusException.class, () -> service.personalProfile("person@example.com",
                new OnboardingDtos.PersonalProfile("Nirav Patel", "India", LocalDate.now().minusYears(17),
                        "Employed", null, 0)));
    }

    @Test
    void restoresSavedExpenseDebtAndAssetDetails() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        FinancialProfileEntity profile = new FinancialProfileEntity(user.getId());
        profile.setExpenses(List.of(new OnboardingDtos.ExpenseItem("Food", "Food", BigDecimal.valueOf(450),
                "INR", "Monthly")));
        profile.setLiabilities(List.of(new OnboardingDtos.Liability("Home loan", "Home loan",
                BigDecimal.valueOf(50000), "INR", null, BigDecimal.valueOf(5000), null, "Monthly")));
        profile.setFinancialAssets(List.of(new OnboardingDtos.FinancialAsset("FD", "FD",
                BigDecimal.valueOf(100000), "INR", "SAVINGS")));

        OnboardingDtos.Profile restored = mapper.toProfile(user, profile, null, null, null, List.of());

        assertEquals(1, restored.financialDetails().expenses().size());
        assertEquals(1, restored.financialDetails().liabilities().size());
        assertEquals(1, restored.financialDetails().assets().size());
    }

    @Test
    void convertsBiweeklyIncomeToItsMonthlyEquivalent() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        FinancialProfileEntity profile = new FinancialProfileEntity(user.getId());
        FinancialPreferencesEntity currencyPreferences = new FinancialPreferencesEntity(user.getId());
        currencyPreferences.updateInternationalPreferences(new OnboardingDtos.FinancialPreferencesUpgrade(
                "India", "INR", "INR", "INR", null, null, null, null, null));
        when(users.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        when(financial.findById(user.getId())).thenReturn(Optional.of(profile));
        when(preferences.findById(user.getId())).thenReturn(Optional.of(currencyPreferences));

        service.financialDetails("person@example.com", new OnboardingDtos.FinancialDetails(null, null,
                List.of(new OnboardingDtos.IncomeSource("Salary", "Salary", BigDecimal.valueOf(100),
                        "INR", "Biweekly", null)), List.of(), List.of(), List.of(), List.of(), 4));

        assertEquals(new BigDecimal("216.67"), profile.getMonthlyIncome());
    }
}
