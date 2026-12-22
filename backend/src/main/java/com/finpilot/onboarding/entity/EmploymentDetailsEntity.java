package com.finpilot.onboarding.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "employment_details")
public class EmploymentDetailsEntity {
    @Id
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "employment_type")
    private String employmentType;
    private String industry;
    @Column(name = "years_experience")
    private java.math.BigDecimal yearsExperience;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    protected EmploymentDetailsEntity() {}
    public EmploymentDetailsEntity(UUID userId) { this.userId = userId; }
    public UUID getUserId() { return userId; }
    public String getEmploymentType() { return employmentType; }
    public String getIndustry() { return industry; }
    public java.math.BigDecimal getYearsExperience() { return yearsExperience; }
    public void update(String type, String industry, java.math.BigDecimal years) { this.employmentType = type; this.industry = industry; this.yearsExperience = years; this.updatedAt = Instant.now(); }
}
