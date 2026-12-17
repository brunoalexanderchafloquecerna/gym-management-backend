package com.brunochafloque.gym_management_backend.user.application.port.in.role;

import com.brunochafloque.gym_management_backend.user.application.result.RoleDetailResult;

public interface FindRoleWithPermissionDetailsByIdUseCase {

  RoleDetailResult findWithPermissionDetailsById(Long roleId);
}
