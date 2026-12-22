package com.finpilot.onboarding.repository;

import com.finpilot.onboarding.entity.EmploymentDetailsEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmploymentDetailsRepository extends JpaRepository<EmploymentDetailsEntity, UUID> {}
