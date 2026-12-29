package com.finpilot.goals.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class GoalCalculationsTest {
    private final LocalDate today = LocalDate.of(2026, 12, 29);

    @Test
    void roundsMonthlyNeedUpToCentsAcrossWholeMonths() {
        BigDecimal monthlyNeeded = GoalCalculations.monthlyNeeded(
                new BigDecimal("100.00"), BigDecimal.ZERO, today.plusMonths(3), today);

        assertEquals(new BigDecimal("33.34"), monthlyNeeded);
    }

    @Test
    void treatsDeadlineUnderOneMonthAsOneMonthlyContribution() {
        BigDecimal monthlyNeeded = GoalCalculations.monthlyNeeded(
                new BigDecimal("250.00"), new BigDecimal("100.00"), today.plusDays(4), today);

        assertEquals(new BigDecimal("150.00"), monthlyNeeded);
    }

    @Test
    void treatsPastDeadlineAsImmediateAndReachedGoalAsZeroNeed() {
        assertEquals(new BigDecimal("75.00"), GoalCalculations.monthlyNeeded(
                new BigDecimal("100.00"), new BigDecimal("25.00"), today.minusDays(1), today));
        assertEquals(new BigDecimal("0.00"), GoalCalculations.monthlyNeeded(
                new BigDecimal("100.00"), new BigDecimal("100.00"), today.minusDays(1), today));
    }

    @Test
    void comparesActualSavingsToPlannedProgress() {
        LocalDate created = today.minusDays(50);
        LocalDate deadline = today.plusDays(50);

        assertEquals("Ahead", GoalCalculations.progressStatus("ACTIVE",
                new BigDecimal("100.00"), new BigDecimal("60.00"), BigDecimal.ZERO,
                deadline, created, today));
        assertEquals("Behind", GoalCalculations.progressStatus("ACTIVE",
                new BigDecimal("100.00"), new BigDecimal("40.00"), BigDecimal.ZERO,
                deadline, created, today));
        assertEquals("Completed", GoalCalculations.progressStatus("ACTIVE",
                new BigDecimal("100.00"), new BigDecimal("100.00"), BigDecimal.ZERO,
                deadline, created, today));
    }
}
