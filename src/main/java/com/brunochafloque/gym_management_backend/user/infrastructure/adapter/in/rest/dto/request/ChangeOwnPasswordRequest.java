package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ChangeOwnPasswordRequest(
    @Schema(description = "Current account password") @NotBlank String currentPassword,
    @Schema(description = "New password matching identity.security.password-regex") @NotBlank String newPassword) {

}
