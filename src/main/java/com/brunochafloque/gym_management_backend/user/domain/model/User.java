package com.brunochafloque.gym_management_backend.user.domain.model;

import com.brunochafloque.gym_management_backend.user.domain.exception.UserArgumentException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class User {

  private static final int MAX_IDENTIFICATION_FIELDS_LENGTH = 100;

  private final UUID id;
  private String name;
  private String username;
  private String email;
  private String passwordHash;
  private boolean active;
  private final Set<Role> roles;
  private final LocalDateTime createdAt;
  private final LocalDateTime updatedAt;

  private User(UUID id, String name, String username, String email, String passwordHash,
      boolean active, Set<Role> roles, LocalDateTime createdAt, LocalDateTime updatedAt) {
    this.id = id;
    this.name = name;
    this.username = username;
    this.email = email;
    this.passwordHash = passwordHash;
    this.active = active;
    this.roles = roles != null ? new HashSet<>(roles) : new HashSet<>();
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  public static User create(String name, String username, String email, String passwordHash,
      Set<Role> roles) {
    validateInformation(name, username, email);
    validatePasswordHash(passwordHash);
    String validEmail = validateEmail(email);
    return new User(null, name, username, validEmail, passwordHash, true, roles, null, null);
  }

  public static User restore(UUID id, String name, String username, String email,
      String passwordHash, boolean active, Set<Role> roles, LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    return new User(id, name, username, email, passwordHash, active, roles, createdAt, updatedAt);
  }

  private static String validateEmail(String email) {
    if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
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

  public void updateInformation(String name, String username, String email, Set<Role> roles) {
    validateInformation(name, username, email);
    String validEmail = validateEmail(email);
    this.name = name;
    this.username = username;
    this.email = validEmail;
    syncRoles(roles);
  }

  public void syncRoles(Set<Role> newRoles) {
    this.roles.clear();
    if (newRoles != null) {
      this.roles.addAll(newRoles);
    }
  }

  public Set<String> getAllPermissionCodes() {
    return roles.stream().flatMap(role -> role.getPermissions().stream()).map(Permission::getCode)
        .collect(Collectors.toUnmodifiableSet());
  }

  public Set<String> getRoleNames() {
    return roles.stream().map(Role::getName).collect(Collectors.toUnmodifiableSet());
  }

  public void activate() {
    this.active = true;
  }

  public void deactivate() {
    this.active = false;
  }

  public boolean isSuperAdmin() {
    return this.roles.stream()
        .anyMatch(role -> "SUPER_ADMIN".equals(role.getName()));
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

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public Set<Role> getRoles() {
    return Collections.unmodifiableSet(roles);
  }
}
