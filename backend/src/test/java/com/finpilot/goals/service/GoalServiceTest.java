package com.finpilot.goals.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.finpilot.goals.entity.GoalEntity;
import com.finpilot.goals.repository.GoalContributionRepository;
import com.finpilot.goals.repository.GoalRepository;
import com.finpilot.onboarding.entity.FinancialProfileEntity;
import com.finpilot.onboarding.repository.FinancialProfileRepository;
import com.finpilot.user.entity.UserEntity;
import com.finpilot.user.entity.UserProfileEntity;
import com.finpilot.user.repository.UserProfileRepository;
import com.finpilot.user.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class GoalServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final GoalRepository goals = mock(GoalRepository.class);
    private final GoalContributionRepository contributions = mock(GoalContributionRepository.class);
    private final FinancialProfileRepository financial = mock(FinancialProfileRepository.class);
    private final UserProfileRepository userProfiles = mock(UserProfileRepository.class);
    private final GoalService service = new GoalService(users, goals, contributions, financial, userProfiles);

    @Test
    void addsMonthlyNeedsForAllActiveGoalsAndComparesWithAvailableMoney() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        FinancialProfileEntity profile = new FinancialProfileEntity(user.getId());
        profile.incomeDetails(new BigDecimal("10000"), new BigDecimal("4000"), new BigDecimal("1000"),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, false, false, false, null, null, null);
        GoalEntity sixMonthGoal = goal(user.getId(), "6000", LocalDate.now().plusMonths(6), "ACTIVE");
        GoalEntity threeMonthGoal = goal(user.getId(), "6000", LocalDate.now().plusMonths(3), "ACTIVE");
        GoalEntity pausedGoal = goal(user.getId(), "10000", LocalDate.now().plusMonths(1), "PAUSED");
        when(users.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(goals.findByUserIdOrderByCreatedAtDesc(user.getId()))
                .thenReturn(List.of(sixMonthGoal, threeMonthGoal, pausedGoal));
        when(contributions.findByGoalIdOrderByContributionDateDescCreatedAtDesc(any(UUID.class)))
                .thenReturn(List.of());
        when(financial.findById(user.getId())).thenReturn(Optional.of(profile));
        UserProfileEntity userProfile = new UserProfileEntity(user.getId());
        userProfile.updateSettings("INR", null);
        when(userProfiles.findById(user.getId())).thenReturn(Optional.of(userProfile));

        var overview = service.overview(user.getEmail());

        assertEquals(new BigDecimal("3000.00"), overview.totalMonthlyNeeded());
        assertEquals(new BigDecimal("5000"), overview.monthlySurplus());
        assertEquals("ON_TRACK", overview.affordabilityStatus());
        assertEquals("INR", overview.currency());
    }

    @Test
    void scopesGoalLookupsToTheAuthenticatedUser() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        UUID otherUsersGoal = UUID.randomUUID();
        when(users.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(goals.findByIdAndUserId(otherUsersGoal, user.getId())).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.get(user.getEmail(), otherUsersGoal));
        verify(goals).findByIdAndUserId(otherUsersGoal, user.getId());
    }

    @Test
    void defaultsMissingGoalTypeAndPrioritySafely() {
        UserEntity user = new UserEntity("person@example.com", "hash", "Nirav", "Patel");
        when(users.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(goals.save(any(GoalEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(contributions.findByGoalIdOrderByContributionDateDescCreatedAtDesc(any(UUID.class)))
                .thenReturn(List.of());

        service.create(user.getEmail(), new com.finpilot.goals.dto.GoalsDtos.GoalRequest(
                null, null, new BigDecimal("1000"), LocalDate.now().plusMonths(6), null, null));

        verify(goals).save(argThat(goal -> "Custom".equals(goal.getType())
                && "Custom goal".equals(goal.getName())
                && "MEDIUM".equals(goal.getPriority())));
    }

    private GoalEntity goal(UUID userId, String target, LocalDate date, String status) {
        return new GoalEntity(userId, "Travel", "Travel goal", new BigDecimal(target),
                date, BigDecimal.ZERO, "MEDIUM", status, false);
    }
}
