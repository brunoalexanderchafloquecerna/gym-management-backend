package com.brunochafloque.gym_management_backend.user.application.port.in.permission;

import com.brunochafloque.gym_management_backend.user.application.command.PermissionCommand;
import com.brunochafloque.gym_management_backend.user.domain.model.Permission;

public interface CreatePermissionUseCase {

  Permission create(PermissionCommand command);
}
