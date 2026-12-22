package com.finpilot.auth.repository;

import com.finpilot.auth.entity.UserSessionEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSessionRepository extends JpaRepository<UserSessionEntity, UUID> {
    Optional<UserSessionEntity> findByIdAndRevokedAtIsNull(UUID id);
    Optional<UserSessionEntity> findByRefreshTokenHashAndRevokedAtIsNull(String refreshTokenHash);
    List<UserSessionEntity> findByUserIdAndRevokedAtIsNull(UUID userId);
    Page<UserSessionEntity> findByUserIdAndRevokedAtIsNullAndExpiresAtAfter(UUID userId, Instant now, Pageable pageable);
}
