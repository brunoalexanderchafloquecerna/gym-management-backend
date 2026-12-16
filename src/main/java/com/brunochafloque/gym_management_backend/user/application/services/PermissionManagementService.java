package com.brunochafloque.gym_management_backend.user.application.services;

import com.brunochafloque.gym_management_backend.user.application.command.PermissionCommand;
import com.brunochafloque.gym_management_backend.user.application.port.in.permission.CreatePermissionUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.permission.FindAllPermissionsUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.out.PermissionRepository;
import com.brunochafloque.gym_management_backend.user.domain.model.Permission;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PermissionManagementService implements CreatePermissionUseCase,
    FindAllPermissionsUseCase {

  private final PermissionRepository permissionRepository;

  public PermissionManagementService(PermissionRepository permissionRepository) {
    this.permissionRepository = permissionRepository;
  }

  @Override
  @Transactional
  public Permission create(PermissionCommand command) {
    return permissionRepository.save(Permission.create(command.code(), command.description()));
  }

  @Override
  @Transactional(readOnly = true)
  public Set<Permission> findAll() {
    return permissionRepository.findAll();
  }
}
