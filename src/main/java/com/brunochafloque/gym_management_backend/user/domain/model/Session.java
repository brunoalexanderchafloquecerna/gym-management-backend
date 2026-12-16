package com.brunochafloque.gym_management_backend.user.domain.model;

import com.brunochafloque.gym_management_backend.user.domain.exception.SessionArgumentException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public class Session {

  private final Long id;
  private final UUID userId;
  private String refreshTokenHash;
  private LocalDateTime refreshTokenExpiresAt;
  private LocalDateTime revokedAt;
  private LocalDateTime lastUsedAt;
  private final LocalDateTime createdAt;

  private Session(Long id, UUID userId, String refreshTokenHash,
      LocalDateTime refreshTokenExpiresAt, LocalDateTime revokedAt, LocalDateTime lastUsedAt,
      LocalDateTime createdAt) {
    this.id = id;
    this.userId = userId;
    this.refreshTokenHash = refreshTokenHash;
    this.refreshTokenExpiresAt = refreshTokenExpiresAt;
    this.revokedAt = revokedAt;
    this.lastUsedAt = lastUsedAt;
    this.createdAt = createdAt;
  }

  public static Session create(UUID userId, String refreshTokenHash,
      LocalDateTime refreshTokenExpiresAt) {
    if (userId == null) {
      throw new SessionArgumentException("The userId must not be null");
    }
    validateTokenHash(refreshTokenHash);
    LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
    if (refreshTokenExpiresAt == null || !refreshTokenExpiresAt.isAfter(now)) {
      throw new SessionArgumentException("Refresh token expiration must be after session creation");
    }
    return new Session(null, userId, refreshTokenHash, refreshTokenExpiresAt, null, now, now);
  }

  private static void validateTokenHash(String refreshTokenHash) {
    if (refreshTokenHash == null || refreshTokenHash.isBlank()) {
      throw new SessionArgumentException("Refresh token hash must not be null or blank");
    }
  }

  public static Session restore(Long id, UUID userId, String refreshTokenHash,
      LocalDateTime refreshTokenExpiresAt, LocalDateTime revokedAt, LocalDateTime lastUsedAt,
      LocalDateTime createdAt) {
    return new Session(id, userId, refreshTokenHash, refreshTokenExpiresAt, revokedAt, lastUsedAt,
        createdAt);
  }

  public boolean canRefreshAt() {
    LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
    return this.revokedAt == null && now.isBefore(refreshTokenExpiresAt);
  }

  public void revoke() {
    this.revokedAt = LocalDateTime.now(ZoneOffset.UTC);
  }

  public boolean isRevoked() {
    return revokedAt != null;
  }

  public void rotateRefreshToken(String newRefreshTokenHash,
      LocalDateTime newRefreshTokenExpiresAt) {
    validateTokenHash(newRefreshTokenHash);
    if (!canRefreshAt()) {
      throw new SessionArgumentException("Session is revoked or expired");
    }
    LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
    if (newRefreshTokenExpiresAt == null || !newRefreshTokenExpiresAt.isAfter(now)) {
      throw new SessionArgumentException("New refresh token expiration must be after now");
    }
    this.refreshTokenHash = newRefreshTokenHash;
    this.lastUsedAt = now;
    this.refreshTokenExpiresAt = newRefreshTokenExpiresAt;
  }

  public Long getId() {
    return id;
  }

  public UUID getUserId() {
    return userId;
  }

  public String getRefreshTokenHash() {
    return refreshTokenHash;
  }

  public LocalDateTime getRefreshTokenExpiresAt() {
    return refreshTokenExpiresAt;
  }

  public LocalDateTime getRevokedAt() {
    return revokedAt;
  }

  public LocalDateTime getLastUsedAt() {
    return lastUsedAt;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
