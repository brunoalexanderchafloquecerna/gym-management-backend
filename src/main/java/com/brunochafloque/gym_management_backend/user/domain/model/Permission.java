package com.brunochafloque.gym_management_backend.user.domain.model;

import com.brunochafloque.gym_management_backend.user.domain.exception.PermissionArgumentException;

public class Permission {

  private final Long id;
  private final String code;
  private final String description;

  private Permission(Long id, String code, String description) {
    this.id = id;
    this.code = code;
    this.description = description;
  }

  public static Permission create(String code, String description) {
    if (code == null || code.isBlank()) {
      throw new PermissionArgumentException("The code must not be null or blank");
    }
    return new Permission(null, code, description);
  }

  public static Permission restore(Long id, String code, String description) {
    return new Permission(id, code, description);
  }

  public Long getId() {
    return id;
  }

  public String getCode() {
    return code;
  }

  public String getDescription() {
    return description;
  }
}
