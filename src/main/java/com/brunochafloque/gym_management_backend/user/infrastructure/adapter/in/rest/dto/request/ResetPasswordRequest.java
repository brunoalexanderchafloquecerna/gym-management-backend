package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(@NotBlank String newPassword) {

}
