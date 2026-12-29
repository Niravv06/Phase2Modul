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
@Table(name = "goals")
public class GoalEntity {
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "goal_type", nullable = false)
    private String type;

    @Column(nullable = false)
    private String name;

    @Column(name = "target_amount", nullable = false, precision = 22, scale = 4)
    private BigDecimal targetAmount;

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Column(name = "starting_amount", nullable = false, precision = 22, scale = 4)
    private BigDecimal startingAmount;

    @Column(nullable = false)
    private String priority;

    @Column(nullable = false)
    private String status;

    @Column(name = "onboarding_goal", nullable = false)
    private boolean onboardingGoal;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected GoalEntity() {}

    public GoalEntity(UUID userId, String type, String name, BigDecimal targetAmount,
                      LocalDate targetDate, BigDecimal startingAmount, String priority,
                      String status, boolean onboardingGoal) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.onboardingGoal = onboardingGoal;
        update(type, name, targetAmount, targetDate, startingAmount, priority, status);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getType() { return type; }
    public String getName() { return name; }
    public BigDecimal getTargetAmount() { return targetAmount; }
    public LocalDate getTargetDate() { return targetDate; }
    public BigDecimal getStartingAmount() { return startingAmount; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public boolean isOnboardingGoal() { return onboardingGoal; }
    public Instant getCreatedAt() { return createdAt; }

    public void update(String type, String name, BigDecimal targetAmount, LocalDate targetDate,
                       BigDecimal startingAmount, String priority, String status) {
        this.type = type;
        this.name = name;
        this.targetAmount = targetAmount;
        this.targetDate = targetDate;
        this.startingAmount = startingAmount;
        this.priority = priority;
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void updateDetails(String type, String name, BigDecimal targetAmount, LocalDate targetDate,
                              BigDecimal startingAmount, String priority) {
        update(type, name, targetAmount, targetDate, startingAmount, priority, status);
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }
}
