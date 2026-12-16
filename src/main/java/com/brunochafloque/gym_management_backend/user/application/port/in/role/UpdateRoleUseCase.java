package com.brunochafloque.gym_management_backend.user.application.port.in.role;

import com.brunochafloque.gym_management_backend.user.application.command.RoleCommand;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;

public interface UpdateRoleUseCase {

  Role update(Long id, RoleCommand command);
}
