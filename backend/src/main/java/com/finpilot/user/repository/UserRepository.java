package com.finpilot.user.repository;

import com.finpilot.user.entity.UserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<UserEntity> findByVerificationTokenHash(String tokenHash);
    Optional<UserEntity> findByPasswordResetTokenHash(String tokenHash);
}
