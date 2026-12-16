package com.brunochafloque.gym_management_backend.user.domain.model;

import com.brunochafloque.gym_management_backend.user.domain.exception.RoleArgumentException;
import java.util.Collections;
import java.util.Set;

public class Role {

  private final Long id;
  private String name;
  private String description;
  private final Set<Permission> permissions;

  private Role(Long id, String name, String description, Set<Permission> permissions) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.permissions = permissions;
  }

  public static Role create(String name, String description, Set<Permission> permissions) {
    if (name == null || name.isBlank()) {
      throw new RoleArgumentException("The name must not be null or blank");
    }
    return new Role(null, normalizeName(name), description, permissions);
  }

  public static Role restore(Long id, String name, String description,
      Set<Permission> permissions) {
    return new Role(id, name, description, permissions);
  }

  private static String normalizeName(String rawName) {
    return rawName.trim().toUpperCase().replace(" ", "_");
  }

  public void updateInformation(String name, String description) {
    if (name == null || name.isBlank()) {
      throw new RoleArgumentException("The name must not be null or blank");
    }
    this.name = normalizeName(name);
    this.description = description;
  }

  public void syncPermissions(Set<Permission> permissions) {
    ensureNotSystemRole();
    this.permissions.clear();
    if (permissions != null) {
      this.permissions.addAll(permissions);
    }
  }

  public void ensureNotSystemRole() {
    if ("SUPER_ADMIN".equals(this.name)) {
      throw new RoleArgumentException(
          "The SUPER_ADMIN is a system role; it's not possible modify its permissions or delete it.");
    }
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public Set<Permission> getPermissions() {
    return Collections.unmodifiableSet(this.permissions);
  }
}
