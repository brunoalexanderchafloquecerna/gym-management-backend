package com.brunochafloque.gym_management_backend.user.infrastructure.configuration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PermissionAction {
  READ("read", "leer"),
  CREATE("create", "crear"),
  UPDATE("update", "actualizar"),
  DELETE("delete", "eliminar");

  private final String code;
  private final String verb;
}
