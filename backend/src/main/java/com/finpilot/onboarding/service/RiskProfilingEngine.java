package com.finpilot.onboarding.service;

import com.finpilot.onboarding.dto.OnboardingDtos;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RiskProfilingEngine {
    private final double comfortWeight;
    private final double horizonWeight;
    private final double behaviorWeight;
    private final int conservativeMax;
    private final int moderateMax;

    public RiskProfilingEngine(@Value("${app.risk.weights.comfort:0.4}") double comfortWeight,
                               @Value("${app.risk.weights.horizon:0.3}") double horizonWeight,
                               @Value("${app.risk.weights.behavior:0.3}") double behaviorWeight,
                               @Value("${app.risk.thresholds.conservative-max:35}") int conservativeMax,
                               @Value("${app.risk.thresholds.moderate-max:65}") int moderateMax) {
        if (comfortWeight < 0 || horizonWeight < 0 || behaviorWeight < 0 || Math.abs(comfortWeight + horizonWeight + behaviorWeight - 1.0) > 0.001)
            throw new IllegalArgumentException("Risk profile weights must be non-negative and sum to 1");
        this.comfortWeight = comfortWeight; this.horizonWeight = horizonWeight; this.behaviorWeight = behaviorWeight;
        this.conservativeMax = conservativeMax; this.moderateMax = moderateMax;
    }

    public OnboardingDtos.RiskResult score(OnboardingDtos.RiskQuestionnaire answers) {
        double comfort = (answers.riskComfort() - 1) * 25.0;
        double horizon = Math.min(100, answers.investmentHorizon() * (100.0 / 30));
        double behavior = answers.riskAnswer().equalsIgnoreCase("sell") ? 0 : answers.riskAnswer().equalsIgnoreCase("wait") ? 50 : 100;
        int score = (int) Math.round(comfort * comfortWeight + horizon * horizonWeight + behavior * behaviorWeight);
        String category = score <= conservativeMax ? "Conservative" : score <= moderateMax ? "Moderate" : "Aggressive";
        Map<String, Object> breakdown = new LinkedHashMap<>();
        breakdown.put("comfort", Math.round(comfort * comfortWeight));
        breakdown.put("horizon", Math.round(horizon * horizonWeight));
        breakdown.put("behavior", Math.round(behavior * behaviorWeight));
        return new OnboardingDtos.RiskResult(score, category, null, breakdown);
    }
}
