package com.finpilot.onboarding.repository;

import com.finpilot.onboarding.entity.FinancialPreferencesEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialPreferencesRepository extends JpaRepository<FinancialPreferencesEntity, UUID> {}
