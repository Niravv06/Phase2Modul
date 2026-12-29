package com.finpilot.goals.repository;

import com.finpilot.goals.entity.GoalContributionEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalContributionRepository extends JpaRepository<GoalContributionEntity, UUID> {
    List<GoalContributionEntity> findByGoalIdOrderByContributionDateDescCreatedAtDesc(UUID goalId);
    Optional<GoalContributionEntity> findByIdAndGoalId(UUID id, UUID goalId);
}
