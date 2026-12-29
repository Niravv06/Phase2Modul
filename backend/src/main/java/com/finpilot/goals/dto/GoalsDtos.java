package com.finpilot.goals.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class GoalsDtos {
    private GoalsDtos() {}

    public record GoalRequest(
            @Size(max = 40) String type,
            @Size(max = 160) String name,
            @NotNull @DecimalMin("0.01") @Digits(integer = 18, fraction = 4) BigDecimal targetAmount,
            @NotNull LocalDate targetDate,
            @DecimalMin("0.0") @Digits(integer = 18, fraction = 4) BigDecimal startingAmount,
            @Size(max = 20) String priority) {}

    public record StatusRequest(@NotNull @Size(max = 20) String status) {}

    public record ContributionRequest(
            @NotNull @DecimalMin("0.01") @Digits(integer = 18, fraction = 4) BigDecimal amount,
            @NotNull @PastOrPresent LocalDate contributionDate,
            @Size(max = 240) String note) {}

    public record ContributionResponse(UUID id, BigDecimal amount, LocalDate contributionDate,
                                       String note, Instant createdAt) {}

    public record GoalResponse(
            UUID id,
            String type,
            String name,
            BigDecimal targetAmount,
            LocalDate targetDate,
            BigDecimal startingAmount,
            BigDecimal savedAmount,
            BigDecimal amountLeft,
            BigDecimal monthlyNeeded,
            String priority,
            String lifecycleStatus,
            String progressStatus,
            String nextStep,
            long daysLeft,
            boolean overdue,
            Instant createdAt,
            List<ContributionResponse> contributions) {}

    public record GoalsOverview(
            List<GoalResponse> goals,
            String currency,
            BigDecimal totalTarget,
            BigDecimal totalSaved,
            BigDecimal overallProgress,
            LocalDate nextDeadline,
            BigDecimal monthlySurplus,
            BigDecimal totalMonthlyNeeded,
            String affordabilityStatus,
            String affordabilityMessage,
            BigDecimal suggestedSmallerTarget,
            LocalDate suggestedLaterDate) {}
}
