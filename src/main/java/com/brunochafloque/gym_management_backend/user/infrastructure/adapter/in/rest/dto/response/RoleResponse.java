package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response;

import java.util.Set;

public record RoleResponse(Long id, String name, String description, Set<Long> permissionIds) {

}
