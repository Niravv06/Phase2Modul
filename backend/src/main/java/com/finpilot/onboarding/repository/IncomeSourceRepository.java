package com.finpilot.onboarding.repository;

import com.finpilot.onboarding.entity.IncomeSourceEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncomeSourceRepository extends JpaRepository<IncomeSourceEntity, UUID> {
    List<IncomeSourceEntity> findByUserIdOrderByUpdatedAtAsc(UUID userId);
    Optional<IncomeSourceEntity> findByIdAndUserId(UUID id, UUID userId);
    void deleteByUserId(UUID userId);
}
