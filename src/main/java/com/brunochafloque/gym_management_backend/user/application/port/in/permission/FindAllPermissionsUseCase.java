package com.brunochafloque.gym_management_backend.user.application.port.in.permission;

import com.brunochafloque.gym_management_backend.user.domain.model.Permission;
import java.util.Set;

public interface FindAllPermissionsUseCase {

  Set<Permission> findAll();
}
