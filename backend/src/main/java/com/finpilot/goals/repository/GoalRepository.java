package com.finpilot.goals.repository;

import com.finpilot.goals.entity.GoalEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalRepository extends JpaRepository<GoalEntity, UUID> {
    List<GoalEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<GoalEntity> findByIdAndUserId(UUID id, UUID userId);
    Optional<GoalEntity> findByUserIdAndOnboardingGoalTrue(UUID userId);
}
