package com.finpilot.onboarding.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "income_sources")
public class IncomeSourceEntity {
    @Id
    @Column(name = "id")
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(nullable = true)
    private String name;
    @Column(nullable = false)
    private String category;
    @Column(nullable = false, precision = 38, scale = 4)
    private BigDecimal amount;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(nullable = false)
    private String frequency;
    @Column(name = "next_payment_date")
    private LocalDate nextPaymentDate;
    @Column(name = "main_income", nullable = false)
    private boolean mainIncome;
    @Column(length = 500)
    private String description;
    @Column(name = "estimated_monthly_amount", precision = 38, scale = 4)
    private BigDecimal estimatedMonthlyAmount;
    @Column(name = "business_revenue", precision = 38, scale = 4)
    private BigDecimal businessRevenue;
    @Column(name = "business_expenses", precision = 38, scale = 4)
    private BigDecimal businessExpenses;
    @Column(name = "net_business_profit", precision = 38, scale = 4)
    private BigDecimal netBusinessProfit;
    @Column(name = "owner_withdrawals", precision = 38, scale = 4)
    private BigDecimal ownerWithdrawals;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected IncomeSourceEntity() {}
    public IncomeSourceEntity(UUID userId) { this.id = UUID.randomUUID(); this.userId = userId; }
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public void update(String name, String category, BigDecimal amount, String currency, String frequency,
                       LocalDate nextPaymentDate, boolean mainIncome, String description,
                       BigDecimal estimatedMonthlyAmount, BigDecimal businessRevenue, BigDecimal businessExpenses,
                       BigDecimal netBusinessProfit, BigDecimal ownerWithdrawals) {
        this.name = name; this.category = category; this.amount = amount;
        this.currency = currency == null ? null : currency.toUpperCase();
        this.frequency = frequency; this.nextPaymentDate = nextPaymentDate;
        this.mainIncome = mainIncome; this.description = description;
        this.estimatedMonthlyAmount = estimatedMonthlyAmount;
        this.businessRevenue = businessRevenue; this.businessExpenses = businessExpenses;
        this.netBusinessProfit = netBusinessProfit; this.ownerWithdrawals = ownerWithdrawals;
        this.updatedAt = Instant.now();
    }
    public com.finpilot.onboarding.dto.OnboardingDtos.IncomeSource toDto() {
        return new com.finpilot.onboarding.dto.OnboardingDtos.IncomeSource(
                name, category, amount, currency, frequency, nextPaymentDate, mainIncome);
    }
}
