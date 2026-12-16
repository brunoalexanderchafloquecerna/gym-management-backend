package com.brunochafloque.gym_management_backend.user.application.port.out;

import com.brunochafloque.gym_management_backend.user.domain.model.Permission;
import java.util.Set;

public interface PermissionRepository {

  Permission save(Permission permission);

  Set<Permission> findAll();

  Set<Permission> findAllByIdIn(Set<Long> ids);

  boolean existsByCode(String code);
}
