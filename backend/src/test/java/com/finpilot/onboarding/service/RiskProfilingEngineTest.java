package com.finpilot.onboarding.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.finpilot.onboarding.dto.OnboardingDtos;
import org.junit.jupiter.api.Test;

class RiskProfilingEngineTest {
    private final RiskProfilingEngine engine = new RiskProfilingEngine(0.4, 0.3, 0.3, 35, 65);

    @Test
    void classifiesRiskAndReturnsWeightedBreakdown() {
        var result = engine.score(new OnboardingDtos.RiskQuestionnaire(1, 1, "sell"));

        assertEquals(1, result.riskScore());
        assertEquals("Conservative", result.riskCategory());
        assertEquals(0L, result.scoreBreakdown().get("comfort"));
        assertEquals(1L, result.scoreBreakdown().get("horizon"));
    }

    @Test
    void classifiesHighComfortLongHorizonAsAggressive() {
        var result = engine.score(new OnboardingDtos.RiskQuestionnaire(5, 30, "invest_more"));

        assertEquals(100, result.riskScore());
        assertEquals("Aggressive", result.riskCategory());
    }
}
