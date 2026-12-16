package com.brunochafloque.gym_management_backend.user.application.port.in.role;

import com.brunochafloque.gym_management_backend.user.domain.model.Role;

public interface FindRoleByIdUseCase {

  Role findById(Long roleId);
}
