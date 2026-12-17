package com.brunochafloque.gym_management_backend.user.application.result;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record UserDetailResult(UUID id, String name, String username, String email, boolean active,
                               Set<RoleDetail> roles, LocalDateTime createdAt,
                               LocalDateTime updatedAt) {

  public record RoleDetail(Long id, String name, String description) {

  }
}
