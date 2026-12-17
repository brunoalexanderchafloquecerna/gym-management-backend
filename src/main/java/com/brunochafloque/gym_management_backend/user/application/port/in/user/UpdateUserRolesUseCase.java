package com.brunochafloque.gym_management_backend.user.application.port.in.user;

import com.brunochafloque.gym_management_backend.user.domain.model.User;
import java.util.Set;
import java.util.UUID;

public interface UpdateUserRolesUseCase {

  User updateRoles(UUID userId, Set<Long> roleIds);
}
