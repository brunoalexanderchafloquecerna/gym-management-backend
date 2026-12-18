package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.mapper;

import com.brunochafloque.gym_management_backend.user.application.command.RoleCommand;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.request.RoleRequest;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.in.rest.dto.response.RoleResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface RoleResponseMapper {

  @Mapping(target = "permissionIds", expression = "java(new java.util.HashSet<>(role.getPermissionsIds()))")
  RoleResponse toResponse(Role role);

  RoleCommand toRoleCommand(RoleRequest roleRequest);
}
