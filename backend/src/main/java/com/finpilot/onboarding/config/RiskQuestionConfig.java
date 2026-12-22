package com.finpilot.onboarding.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.risk")
public record RiskQuestionConfig(List<Question> questions) {
    public record Question(String id, String prompt, String type, Integer min, Integer max, List<Option> options) {}
    public record Option(String value, String label) {}

    public RiskQuestionConfig {
        questions = questions == null ? List.of() : List.copyOf(questions);
    }
}
