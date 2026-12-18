package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request;

import java.util.Set;

public record ChangeRolesRequest(Set<Long> roleIds) {

}
