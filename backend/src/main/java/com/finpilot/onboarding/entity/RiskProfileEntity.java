package com.finpilot.onboarding.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "risk_profiles")
public class RiskProfileEntity {
    @Id
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "risk_score", nullable = false)
    private Integer riskScore = 0;
    @Column(name = "risk_category")
    private String riskCategory;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> answers = Map.of();
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "score_breakdown", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> scoreBreakdown = Map.of();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    protected RiskProfileEntity() {}
    public RiskProfileEntity(UUID userId) { this.userId = userId; }
    public UUID getUserId() { return userId; }
    public Integer getRiskScore() { return riskScore; }
    public String getRiskCategory() { return riskCategory; }
    public Map<String, Object> getAnswers() { return answers; }
    public Map<String, Object> getScoreBreakdown() { return scoreBreakdown; }
    public void update(int score, String category, Map<String, Object> answers, Map<String, Object> breakdown) {
        this.riskScore = score; this.riskCategory = category; this.answers = answers; this.scoreBreakdown = breakdown; this.updatedAt = Instant.now();
    }
}
