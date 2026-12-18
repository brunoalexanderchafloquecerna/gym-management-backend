package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.mapper;

import com.brunochafloque.gym_management_backend.user.domain.model.Permission;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response.PermissionResponse;
import org.mapstruct.Mapper;

@Mapper
public interface PermissionResponseMapper {

  PermissionResponse toResponse(Permission permission);
}
