package com.finpilot.goals.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "goal_contributions")
public class GoalContributionEntity {
    @Id
    private UUID id;

    @Column(name = "goal_id", nullable = false)
    private UUID goalId;

    @Column(nullable = false, precision = 22, scale = 4)
    private BigDecimal amount;

    @Column(name = "contribution_date", nullable = false)
    private LocalDate contributionDate;

    @Column(length = 240)
    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected GoalContributionEntity() {}

    public GoalContributionEntity(UUID goalId, BigDecimal amount, LocalDate contributionDate, String note) {
        this.id = UUID.randomUUID();
        this.goalId = goalId;
        update(amount, contributionDate, note);
    }

    public UUID getId() { return id; }
    public UUID getGoalId() { return goalId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getContributionDate() { return contributionDate; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }

    public void update(BigDecimal amount, LocalDate contributionDate, String note) {
        this.amount = amount;
        this.contributionDate = contributionDate;
        this.note = note;
        this.updatedAt = Instant.now();
    }
}
