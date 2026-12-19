package com.brunochafloque.gym_management_backend.user.domain.model;

import com.brunochafloque.gym_management_backend.shared.utils.GeneralConstants;
import com.brunochafloque.gym_management_backend.user.domain.exception.RoleArgumentException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Role {

  private final Long id;
  private String name;
  private String description;
  private final Set<Long> permissionsIds;

  private Role(Long id, String name, String description, Set<Long> permissionsIds) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.permissionsIds = permissionsIds != null ? new HashSet<>(permissionsIds) : new HashSet<>();
  }

  public static Role create(String name, String description, Set<Long> permissionsIds) {
    if (name == null || name.isBlank()) {
      throw new RoleArgumentException("The name must not be null or blank");
    }
    return new Role(null, normalizeName(name), description, permissionsIds);
  }

  public static Role restore(Long id, String name, String description, Set<Long> permissionsIds) {
    return new Role(id, name, description, permissionsIds);
  }

  private static String normalizeName(String rawName) {
    return rawName.trim().toUpperCase().replaceAll("\\s+", "_");
  }

  public void updateInformation(String name, String description) {
    if (name == null || name.isBlank()) {
      throw new RoleArgumentException("The name must not be null or blank");
    }
    this.name = normalizeName(name);
    this.description = description;
  }

  public void syncPermissions(Set<Long> permissionsIds) {
    ensureNotSystemRole();
    this.permissionsIds.clear();
    if (permissionsIds != null) {
      this.permissionsIds.addAll(permissionsIds);
    }
  }

  public void ensureNotSystemRole() {
    if (GeneralConstants.SYSTEM_ROLE_NAME.equals(this.name)) {
      throw new RoleArgumentException(
          "The %s is a system role; it's not possible modify or delete it.".formatted(
              GeneralConstants.SYSTEM_ROLE_NAME));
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

  public Set<Long> getPermissionsIds() {
    return Collections.unmodifiableSet(this.permissionsIds);
  }
}
