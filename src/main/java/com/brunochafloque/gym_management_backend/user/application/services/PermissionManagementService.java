package com.brunochafloque.gym_management_backend.user.application.services;

import com.brunochafloque.gym_management_backend.user.application.port.in.permission.FindAllPermissionsUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.out.PermissionRepository;
import com.brunochafloque.gym_management_backend.user.domain.model.Permission;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PermissionManagementService implements FindAllPermissionsUseCase {

  private final PermissionRepository permissionRepository;

  public PermissionManagementService(PermissionRepository permissionRepository) {
    this.permissionRepository = permissionRepository;
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAnyAuthority('permissions:read', 'roles:read', 'roles:create', 'roles:update')")
  public List<Permission> findAll() {
    return permissionRepository.findAll();
  }
}
