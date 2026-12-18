package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record RoleRequest(
    @Schema(description = "The new role name", example = "ADMINISTRADOR") @NotBlank String name,
    @Schema(description = "The role description", example = "Administrador con acceso completo al sistema") String description,
    @Schema(description = "The permissions ids", example = "[1, 2, 3]") Set<Long> permissionIds) {

}
