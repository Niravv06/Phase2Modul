package com.finpilot.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_sessions")
public class UserSessionEntity {
    @Id
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "refresh_token_hash", nullable = false)
    private String refreshTokenHash;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "revoked_at")
    private Instant revokedAt;
    @Column(name = "user_agent")
    private String userAgent;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "last_used_at", nullable = false)
    private Instant lastUsedAt;

    protected UserSessionEntity() {}
    public UserSessionEntity(UUID userId, String refreshTokenHash, Instant expiresAt, String userAgent) {
        this.id = UUID.randomUUID(); this.userId = userId; this.refreshTokenHash = refreshTokenHash;
        this.expiresAt = expiresAt; this.userAgent = userAgent; this.createdAt = Instant.now(); this.lastUsedAt = this.createdAt;
    }
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getRefreshTokenHash() { return refreshTokenHash; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public String getUserAgent() { return userAgent; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastUsedAt() { return lastUsedAt; }
    public void rotate(String hash, Instant expiry) { this.refreshTokenHash = hash; this.expiresAt = expiry; this.lastUsedAt = Instant.now(); }
    public void revoke() { this.revokedAt = Instant.now(); }
}
