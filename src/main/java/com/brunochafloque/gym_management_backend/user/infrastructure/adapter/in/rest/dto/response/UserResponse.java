package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record UserResponse(UUID id, String name, String username, String email, boolean active,
                           Set<Long> roleIds, UUID recordedBy, LocalDateTime createdAt,
                           LocalDateTime updatedAt) {

}
