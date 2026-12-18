package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record CreateUserRequest(@NotBlank @Size(max = 100) String name,
                                @NotBlank @Size(max = 100) String username,
                                @NotBlank @Email @Size(max = 100) String email,
                                @NotBlank String password, Set<Long> roleIds) {

}
