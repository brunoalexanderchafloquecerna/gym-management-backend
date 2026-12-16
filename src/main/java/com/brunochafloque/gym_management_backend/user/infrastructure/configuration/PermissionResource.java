package com.brunochafloque.gym_management_backend.user.infrastructure.configuration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PermissionResource {
  USERS("users", "usuarios"),
  ROLES("roles", "roles"),
  MEMBERS("members", "miembros"),
  PLANS("plans", "planes"),
  MEMBERSHIPS("memberships", "membresías"),
  PAYMENTS("payments", "pagos"),
  ACCESSES("accesses", "asistencias");

  private final String code;
  private final String label;
}
