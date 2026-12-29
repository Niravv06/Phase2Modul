package com.finpilot.goals.service;

import com.finpilot.goals.dto.GoalsDtos;
import com.finpilot.goals.entity.GoalContributionEntity;
import com.finpilot.goals.entity.GoalEntity;
import com.finpilot.goals.repository.GoalContributionRepository;
import com.finpilot.goals.repository.GoalRepository;
import com.finpilot.onboarding.dto.OnboardingDtos;
import com.finpilot.onboarding.entity.FinancialProfileEntity;
import com.finpilot.onboarding.repository.FinancialProfileRepository;
import com.finpilot.user.entity.UserEntity;
import com.finpilot.user.entity.UserProfileEntity;
import com.finpilot.user.repository.UserProfileRepository;
import com.finpilot.user.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GoalService {
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final Set<String> GOAL_TYPES = Set.of(
            "Emergency fund", "Bike/Car", "Home", "Education", "Travel", "Wedding", "Gadget", "Custom");
    private static final Set<String> PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH");

    private final UserRepository users;
    private final GoalRepository goals;
    private final GoalContributionRepository contributions;
    private final FinancialProfileRepository financialProfiles;
    private final UserProfileRepository userProfiles;

    public GoalService(UserRepository users, GoalRepository goals,
                       GoalContributionRepository contributions,
                       FinancialProfileRepository financialProfiles,
                       UserProfileRepository userProfiles) {
        this.users = users;
        this.goals = goals;
        this.contributions = contributions;
        this.financialProfiles = financialProfiles;
        this.userProfiles = userProfiles;
    }

    @Transactional(readOnly = true)
    public GoalsDtos.GoalsOverview overview(String email) {
        UserEntity user = requireUser(email);
        List<GoalsDtos.GoalResponse> items = goals.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toResponse).toList();
        BigDecimal targetTotal = items.stream().map(GoalsDtos.GoalResponse::targetAmount)
                .reduce(ZERO, BigDecimal::add);
        BigDecimal savedTotal = items.stream().map(GoalsDtos.GoalResponse::savedAmount)
                .reduce(ZERO, BigDecimal::add);
        BigDecimal progress = GoalCalculations.progressPercent(targetTotal, savedTotal);
        List<GoalsDtos.GoalResponse> active = items.stream()
                .filter(this::isActiveAndUnfinished).toList();
        BigDecimal activeNeed = active.stream().map(GoalsDtos.GoalResponse::monthlyNeeded)
                .reduce(ZERO, BigDecimal::add);
        BigDecimal activeRemaining = active.stream().map(GoalsDtos.GoalResponse::amountLeft)
                .reduce(ZERO, BigDecimal::add);
        BigDecimal activeTargets = active.stream().map(GoalsDtos.GoalResponse::targetAmount)
                .reduce(ZERO, BigDecimal::add);
        BigDecimal activeSaved = active.stream().map(GoalsDtos.GoalResponse::savedAmount)
                .reduce(ZERO, BigDecimal::add);
        BigDecimal surplus = monthlySurplus(user.getId());
        LocalDate deadline = active.stream().map(GoalsDtos.GoalResponse::targetDate)
                .min(LocalDate::compareTo).orElse(null);
        String affordability = affordability(activeNeed, surplus);
        LocalDate laterDate = null;
        BigDecimal smallerTarget = null;
        if (activeNeed.compareTo(surplus) > 0 || surplus.signum() <= 0 && activeNeed.signum() > 0) {
            if (surplus.signum() > 0 && activeRemaining.signum() > 0) {
                long months = activeRemaining.divide(surplus, 0, RoundingMode.CEILING).longValue();
                laterDate = LocalDate.now().plusMonths(Math.max(1, months));
                if (deadline != null) {
                    long timeToDeadline = Math.max(1, ChronoUnit.MONTHS.between(
                            LocalDate.now().withDayOfMonth(1), deadline.withDayOfMonth(1)));
                    smallerTarget = activeSaved.add(surplus.multiply(BigDecimal.valueOf(timeToDeadline)))
                            .min(activeTargets).setScale(2, RoundingMode.HALF_UP);
                }
            } else if (deadline != null) {
                smallerTarget = activeSaved.setScale(2, RoundingMode.HALF_UP);
            }
        }
        String currency = userProfiles.findById(user.getId())
                .map(UserProfileEntity::getCurrency).filter(value -> value != null && !value.isBlank())
                .orElse("INR");
        return new GoalsDtos.GoalsOverview(items, currency, targetTotal, savedTotal, progress,
                deadline, surplus, activeNeed, affordability,
                affordabilityMessage(affordability, activeNeed, surplus, laterDate, smallerTarget),
                smallerTarget, laterDate);
    }

    @Transactional
    public GoalsDtos.GoalResponse create(String email, GoalsDtos.GoalRequest request) {
        UserEntity user = requireUser(email);
        String type = safeType(request.type());
        GoalEntity goal = new GoalEntity(user.getId(), type, safeName(type, request.name()),
                request.targetAmount(), request.targetDate(), safeStartingAmount(request.startingAmount()),
                safePriority(request.priority()), "ACTIVE", false);
        return toResponse(goals.save(goal));
    }

    @Transactional(readOnly = true)
    public GoalsDtos.GoalResponse get(String email, UUID goalId) {
        UserEntity user = requireUser(email);
        return toResponse(requireGoal(goalId, user.getId()));
    }

    @Transactional
    public GoalsDtos.GoalResponse update(String email, UUID goalId, GoalsDtos.GoalRequest request) {
        UserEntity user = requireUser(email);
        GoalEntity goal = requireGoal(goalId, user.getId());
        goal.updateDetails(safeType(request.type()), safeName(safeType(request.type()), request.name()),
                request.targetAmount(), request.targetDate(),
                request.startingAmount() == null ? goal.getStartingAmount() : safeStartingAmount(request.startingAmount()),
                safePriority(request.priority()));
        return toResponse(goals.save(goal));
    }

    @Transactional
    public void delete(String email, UUID goalId) {
        UserEntity user = requireUser(email);
        goals.delete(requireGoal(goalId, user.getId()));
    }

    @Transactional
    public GoalsDtos.GoalResponse setStatus(String email, UUID goalId, String status) {
        UserEntity user = requireUser(email);
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!Set.of("ACTIVE", "PAUSED", "COMPLETED").contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Goal status must be active, paused, or completed");
        }
        GoalEntity goal = requireGoal(goalId, user.getId());
        goal.setStatus(normalized);
        return toResponse(goals.save(goal));
    }

    @Transactional
    public GoalsDtos.GoalResponse addContribution(String email, UUID goalId,
                                                   GoalsDtos.ContributionRequest request) {
        UserEntity user = requireUser(email);
        GoalEntity goal = requireGoal(goalId, user.getId());
        contributions.save(new GoalContributionEntity(goal.getId(), request.amount(),
                request.contributionDate(), cleanNote(request.note())));
        return toResponse(goal);
    }

    @Transactional
    public GoalsDtos.GoalResponse updateContribution(String email, UUID goalId, UUID contributionId,
                                                      GoalsDtos.ContributionRequest request) {
        UserEntity user = requireUser(email);
        GoalEntity goal = requireGoal(goalId, user.getId());
        GoalContributionEntity contribution = contributions.findByIdAndGoalId(contributionId, goal.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contribution not found"));
        contribution.update(request.amount(), request.contributionDate(), cleanNote(request.note()));
        contributions.save(contribution);
        return toResponse(goal);
    }

    @Transactional
    public GoalsDtos.GoalResponse deleteContribution(String email, UUID goalId, UUID contributionId) {
        UserEntity user = requireUser(email);
        GoalEntity goal = requireGoal(goalId, user.getId());
        GoalContributionEntity contribution = contributions.findByIdAndGoalId(contributionId, goal.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contribution not found"));
        contributions.delete(contribution);
        return toResponse(goal);
    }

    @Transactional
    public void saveOnboardingGoal(UUID userId, OnboardingDtos.Goal legacyGoal) {
        String type = safeType(legacyGoal.category());
        GoalEntity goal = goals.findByUserIdAndOnboardingGoalTrue(userId).orElse(null);
        if (goal == null) {
            goal = new GoalEntity(userId, type, safeName(type, legacyGoal.name()),
                    legacyGoal.targetAmount(), legacyGoal.targetDate(),
                    safeStartingAmount(legacyGoal.currentSavings()), "MEDIUM",
                    legacyGoal.completed() ? "COMPLETED" : "ACTIVE", true);
        } else {
            BigDecimal startingAmount = goal.getStartingAmount();
            if (contributions.findByGoalIdOrderByContributionDateDescCreatedAtDesc(goal.getId()).isEmpty()) {
                startingAmount = safeStartingAmount(legacyGoal.currentSavings());
            }
            goal.update(type, safeName(type, legacyGoal.name()), legacyGoal.targetAmount(),
                    legacyGoal.targetDate(), startingAmount, safePriority(goal.getPriority()),
                    legacyGoal.completed() ? "COMPLETED" : "ACTIVE");
        }
        goals.save(goal);
    }

    @Transactional(readOnly = true)
    public OnboardingDtos.Goal onboardingGoal(UUID userId) {
        return goals.findByUserIdAndOnboardingGoalTrue(userId)
                .map(goal -> {
                    GoalsDtos.GoalResponse response = toResponse(goal);
                    return new OnboardingDtos.Goal(response.name(), response.type(), response.targetAmount(),
                            response.targetDate(), response.monthlyNeeded(), response.savedAmount(),
                            "Completed".equals(response.progressStatus()));
                }).orElse(null);
    }

    private GoalsDtos.GoalResponse toResponse(GoalEntity goal) {
        List<GoalContributionEntity> history = contributions
                .findByGoalIdOrderByContributionDateDescCreatedAtDesc(goal.getId());
        BigDecimal saved = goal.getStartingAmount().add(history.stream()
                .map(GoalContributionEntity::getAmount).reduce(ZERO, BigDecimal::add));
        BigDecimal amountLeft = goal.getTargetAmount().subtract(saved).max(ZERO);
        LocalDate today = LocalDate.now();
        LocalDate targetDate = goal.getTargetDate();
        LocalDate createdDate = goal.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate();
        String progressStatus = GoalCalculations.progressStatus(goal.getStatus(), goal.getTargetAmount(),
                saved, goal.getStartingAmount(), targetDate, createdDate, today);
        BigDecimal monthlyNeeded = GoalCalculations.monthlyNeeded(goal.getTargetAmount(), saved, targetDate, today);
        long daysLeft = Math.max(0, ChronoUnit.DAYS.between(today, targetDate));
        return new GoalsDtos.GoalResponse(goal.getId(), goal.getType(), goal.getName(),
                goal.getTargetAmount(), targetDate, goal.getStartingAmount(), saved, amountLeft,
                monthlyNeeded, goal.getPriority(), goal.getStatus(), progressStatus,
                nextStep(goal.getStatus(), progressStatus, monthlyNeeded, targetDate.isBefore(today)),
                daysLeft, targetDate.isBefore(today), goal.getCreatedAt(),
                history.stream().map(item -> new GoalsDtos.ContributionResponse(item.getId(),
                        item.getAmount(), item.getContributionDate(), item.getNote(), item.getCreatedAt())).toList());
    }

    private BigDecimal monthlySurplus(UUID userId) {
        FinancialProfileEntity profile = financialProfiles.findById(userId).orElse(null);
        if (profile == null) return ZERO;
        BigDecimal income = valueOrZero(profile.getMonthlyIncome());
        BigDecimal expenses = valueOrZero(profile.getMonthlyExpenses());
        BigDecimal emis = valueOrZero(profile.getMonthlyEmis());
        return income.subtract(expenses).subtract(emis);
    }

    private boolean isActiveAndUnfinished(GoalsDtos.GoalResponse item) {
        return "ACTIVE".equals(item.lifecycleStatus()) && item.amountLeft().signum() > 0;
    }

    private String affordability(BigDecimal monthlyNeeded, BigDecimal surplus) {
        if (monthlyNeeded.signum() == 0) return "ON_TRACK";
        if (surplus.signum() <= 0 || monthlyNeeded.compareTo(surplus) > 0) return "NOT_POSSIBLE_YET";
        if (monthlyNeeded.compareTo(surplus.multiply(new BigDecimal("0.80"))) > 0) return "TIGHT";
        return "ON_TRACK";
    }

    private String affordabilityMessage(String status, BigDecimal monthlyNeeded, BigDecimal surplus,
                                        LocalDate laterDate, BigDecimal smallerTarget) {
        if (monthlyNeeded.signum() == 0) return "Your active goals do not need additional monthly savings right now.";
        if ("ON_TRACK".equals(status)) return "Your monthly goal plan fits within the money left after expenses and EMI.";
        if ("TIGHT".equals(status)) return "Your goals fit, but leave little room in your monthly budget.";
        if (surplus.signum() <= 0) return "There is no money left after expenses and EMI. Consider a smaller target or a later date.";
        if (laterDate != null) return "Try a later finish date or reduce the combined target.";
        return "Consider a smaller target or a later date to bring the monthly amount within your budget.";
    }

    private String nextStep(String lifecycle, String progress, BigDecimal monthlyNeeded, boolean overdue) {
        if ("COMPLETED".equals(lifecycle) || "Completed".equals(progress)) return "Celebrate this milestone and choose what is next.";
        if ("PAUSED".equals(lifecycle)) return "Resume this goal when you are ready.";
        if (overdue || "Behind".equals(progress)) return "Save more each month or choose a later date.";
        if ("Ahead".equals(progress)) return "Keep your current saving pace.";
        return "Set aside your monthly goal amount to stay on track.";
    }

    private GoalEntity requireGoal(UUID goalId, UUID userId) {
        return goals.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Goal not found"));
    }

    private UserEntity requireUser(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private String safeType(String type) {
        String candidate = type == null ? "" : type.trim();
        return GOAL_TYPES.stream().filter(value -> value.equalsIgnoreCase(candidate)).findFirst().orElse("Custom");
    }

    private String safeName(String type, String name) {
        if (name != null && !name.isBlank()) return name.trim();
        return "Custom".equals(type) ? "Custom goal" : type;
    }

    private String safePriority(String priority) {
        String candidate = priority == null ? "" : priority.trim().toUpperCase(Locale.ROOT);
        return PRIORITIES.contains(candidate) ? candidate : "MEDIUM";
    }

    private BigDecimal safeStartingAmount(BigDecimal amount) {
        return amount == null ? ZERO : amount;
    }

    private String cleanNote(String note) {
        return note == null || note.isBlank() ? null : note.trim();
    }

    private BigDecimal valueOrZero(BigDecimal value) {
        return value == null ? ZERO : value;
    }
}
