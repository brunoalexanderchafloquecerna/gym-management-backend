package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @Schema(description = "Email used to sign in", example = "user@example.com") @NotBlank @Email @Size(max = 100) String email,
    @Schema(description = "Account password", example = "correct-horse-battery") @NotBlank String password) {

}
