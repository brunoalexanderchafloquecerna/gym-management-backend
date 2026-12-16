package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DeactivateMemberRequest(@NotBlank String deactivateReason) {

}
