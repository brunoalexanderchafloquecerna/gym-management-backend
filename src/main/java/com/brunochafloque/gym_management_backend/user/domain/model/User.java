package com.brunochafloque.gym_management_backend.user.domain.model;

import com.brunochafloque.gym_management_backend.shared.utils.GeneralConstants;
import com.brunochafloque.gym_management_backend.user.domain.exception.UserArgumentException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class User {

  private static final int MAX_IDENTIFICATION_FIELDS_LENGTH = 100;

  private final UUID id;
  private String name;
  private String username;
  private String email;
  private String passwordHash;
  private boolean active;
  private final Set<Long> roleIds;
  private final UUID recordedBy;
  private final LocalDateTime createdAt;
  private final LocalDateTime updatedAt;

  private User(UUID id, String name, String username, String email, String passwordHash,
      boolean active, Set<Long> roleIds, UUID recordedBy, LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    this.id = id;
    this.name = name;
    this.username = username;
    this.email = email;
    this.passwordHash = passwordHash;
    this.active = active;
    this.roleIds = roleIds != null ? new HashSet<>(roleIds) : new HashSet<>();
    this.recordedBy = recordedBy;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  public static User create(String name, String username, String email, String passwordHash,
      Set<Long> roleIds) {
    validateInformation(name, username, email);
    validatePasswordHash(passwordHash);
    String validEmail = validateEmail(email);
    return new User(null, name, username, validEmail, passwordHash, true, roleIds, null, null,
        null);
  }

  public static User restore(UUID id, String name, String username, String email,
      String passwordHash, boolean active, Set<Long> roleIds, UUID recordedBy,
      LocalDateTime createdAt, LocalDateTime updatedAt) {
    return new User(id, name, username, email, passwordHash, active, roleIds, recordedBy, createdAt,
        updatedAt);
  }

  private static String validateEmail(String email) {
    if (!email.matches(GeneralConstants.EMAIL_REGEX)) {
      throw new UserArgumentException("The email must be valid.");
    }
    return email.trim().toLowerCase(Locale.ROOT);
  }

  private static void validateInformation(String name, String username, String email) {
    if (name == null || name.isBlank() || username == null || username.isBlank() || email == null
        || email.isBlank()) {
      throw new UserArgumentException("Name, username, and email must not be null or empty.");
    }
    if (name.length() > MAX_IDENTIFICATION_FIELDS_LENGTH) {
      throw new UserArgumentException(
          "Name must not exceed " + MAX_IDENTIFICATION_FIELDS_LENGTH + " characters");
    }
    if (username.length() > MAX_IDENTIFICATION_FIELDS_LENGTH) {
      throw new UserArgumentException(
          "Name must not exceed " + MAX_IDENTIFICATION_FIELDS_LENGTH + " characters");
    }
    if (email.length() > MAX_IDENTIFICATION_FIELDS_LENGTH) {
      throw new UserArgumentException(
          "Name must not exceed " + MAX_IDENTIFICATION_FIELDS_LENGTH + " characters");
    }
  }

  private static void validatePasswordHash(String passwordHash) {
    if (passwordHash == null || passwordHash.isBlank()) {
      throw new UserArgumentException("Password hash must not be null or blank");
    }
  }

  public void updateInformation(String name, String username, String email) {
    validateInformation(name, username, email);
    String validEmail = validateEmail(email);
    this.name = name;
    this.username = username;
    this.email = validEmail;
  }

  public void updateRoles(Set<Long> newRoleIds) {
    this.roleIds.clear();
    if (newRoleIds != null) {
      this.roleIds.addAll(newRoleIds);
    }
  }

  public void activate() {
    this.active = true;
  }

  public void deactivate() {
    this.active = false;
  }

  public void changePassword(String passwordHash) {
    validatePasswordHash(passwordHash);
    this.passwordHash = passwordHash;
  }

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getUsername() {
    return username;
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public boolean isActive() {
    return active;
  }

  public Set<Long> getRoleIds() {
    return Collections.unmodifiableSet(this.roleIds);
  }

  public UUID getRecordedBy() {
    return recordedBy;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }
}
