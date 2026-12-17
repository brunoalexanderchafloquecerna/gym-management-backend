package com.brunochafloque.gym_management_backend.user.application.result;

import java.util.Set;

public record RoleDetailResult(Long id, String name, String description,
                               Set<PermissionDetails> permissions) {

  public record PermissionDetails(Long id, String code, String description) {

  }
}
