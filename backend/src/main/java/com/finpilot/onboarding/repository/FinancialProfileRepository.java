package com.finpilot.onboarding.repository;

import com.finpilot.onboarding.entity.FinancialProfileEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialProfileRepository extends JpaRepository<FinancialProfileEntity, UUID> {}
