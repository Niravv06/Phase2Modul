package com.finpilot.goals.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class GoalCalculations {
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final int MONEY_SCALE = 2;

    private GoalCalculations() {}

    public static BigDecimal monthlyNeeded(BigDecimal target, BigDecimal saved,
                                           LocalDate targetDate, LocalDate today) {
        BigDecimal remaining = target.subtract(saved).max(ZERO);
        if (remaining.signum() == 0) return ZERO.setScale(MONEY_SCALE);
        if (targetDate.isBefore(today)) return remaining.setScale(MONEY_SCALE, RoundingMode.CEILING);
        long months = ChronoUnit.MONTHS.between(today.withDayOfMonth(1), targetDate.withDayOfMonth(1));
        months = Math.max(1, months);
        return remaining.divide(BigDecimal.valueOf(months), MONEY_SCALE, RoundingMode.CEILING);
    }

    public static String progressStatus(String lifecycleStatus, BigDecimal target, BigDecimal saved,
                                        BigDecimal startingAmount, LocalDate targetDate,
                                        LocalDate createdDate, LocalDate today) {
        if ("COMPLETED".equals(lifecycleStatus) || saved.compareTo(target) >= 0) return "Completed";
        if (targetDate.isBefore(today)) return "Behind";

        long totalDays = ChronoUnit.DAYS.between(createdDate, targetDate);
        if (totalDays <= 0) return saved.compareTo(startingAmount) > 0 ? "Ahead" : "On track";

        long elapsedDays = Math.max(0, ChronoUnit.DAYS.between(createdDate, today));
        BigDecimal planned = startingAmount.add(
                target.subtract(startingAmount).max(ZERO)
                        .multiply(BigDecimal.valueOf(Math.min(elapsedDays, totalDays)))
                        .divide(BigDecimal.valueOf(totalDays), MONEY_SCALE, RoundingMode.HALF_UP));
        int comparison = saved.compareTo(planned);
        if (comparison < 0) return "Behind";
        if (comparison > 0) return "Ahead";
        return "On track";
    }

    public static BigDecimal progressPercent(BigDecimal target, BigDecimal saved) {
        if (target.signum() <= 0) return BigDecimal.ZERO.setScale(2);
        return saved.min(target).multiply(BigDecimal.valueOf(100))
                .divide(target, 2, RoundingMode.HALF_UP);
    }
}
