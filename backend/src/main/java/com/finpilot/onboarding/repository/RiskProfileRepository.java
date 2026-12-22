package com.finpilot.onboarding.repository;

import com.finpilot.onboarding.entity.RiskProfileEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskProfileRepository extends JpaRepository<RiskProfileEntity, UUID> {}
