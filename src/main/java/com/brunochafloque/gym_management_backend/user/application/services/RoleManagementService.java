package com.brunochafloque.gym_management_backend.user.application.services;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.user.application.command.RoleCommand;
import com.brunochafloque.gym_management_backend.user.application.exception.PermissionNotFoundException;
import com.brunochafloque.gym_management_backend.user.application.exception.RoleConflictException;
import com.brunochafloque.gym_management_backend.user.application.exception.RoleInUseException;
import com.brunochafloque.gym_management_backend.user.application.exception.RoleNotFoundException;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.CreateRoleUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.DeleteRoleUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.FindAllRolesUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.FindRoleWithPermissionDetailsByIdUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.role.UpdateRoleUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.out.PermissionRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.RoleRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.UserRepository;
import com.brunochafloque.gym_management_backend.user.application.result.RoleDetailResult;
import com.brunochafloque.gym_management_backend.user.domain.model.Permission;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoleManagementService implements CreateRoleUseCase, FindAllRolesUseCase,
    FindRoleWithPermissionDetailsByIdUseCase, UpdateRoleUseCase, DeleteRoleUseCase {

  private final RoleRepository roleRepository;

  private final PermissionRepository permissionRepository;

  private final UserRepository userRepository;

  public RoleManagementService(RoleRepository roleRepository,
      PermissionRepository permissionRepository, UserRepository userRepository) {
    this.roleRepository = roleRepository;
    this.permissionRepository = permissionRepository;
    this.userRepository = userRepository;
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('roles:create')")
  public Role create(RoleCommand command) {
    String roleNameNormalized = command.name().trim().toUpperCase().replaceAll("\\s+", "_");
    if (roleRepository.existsByName(roleNameNormalized)) {
      throw new RoleConflictException("A role with that name already exists");
    }
    Set<Permission> permissions = this.obtainPermissionsByIds(command.permissionIds());
    Set<Long> validPermissions = permissions.stream().map(Permission::getId)
        .collect(Collectors.toSet());
    Role newRole = Role.create(roleNameNormalized, command.description(), validPermissions);
    return roleRepository.save(newRole);
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAnyAuthority('roles:read', 'users:create', 'users:update')")
  public RoleDetailResult findWithPermissionDetailsById(Long roleId) {
    return roleRepository.findByIdWithPermissionDetails(roleId)
        .orElseThrow(() -> new RoleNotFoundException("There is no role with the provided ID."));
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAnyAuthority('roles:read', 'users:create', 'users:update')")
  public PageResult<Role> findAll(PageQuery pageQuery) {
    return roleRepository.findAll(pageQuery);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('roles:update')")
  public Role update(Long id, RoleCommand command) {
    Role roleFound = roleRepository.findById(id)
        .orElseThrow(() -> new RoleNotFoundException("There is no role with the provided ID."));
    roleFound.ensureNotSystemRole();
    String roleNameNormalized = command.name().trim().toUpperCase().replaceAll("\\s+", "_");
    if (!Objects.equals(roleNameNormalized, roleFound.getName()) && roleRepository.existsByName(
        roleNameNormalized)) {
      throw new RoleConflictException("Another role with that name already exists.");
    }
    Set<Permission> permissions = this.obtainPermissionsByIds(command.permissionIds());
    roleFound.updateInformation(roleNameNormalized, command.description());
    Set<Long> validatedPermissionIds = permissions.stream().map(Permission::getId)
        .collect(Collectors.toSet());
    roleFound.syncPermissions(validatedPermissionIds);
    return roleRepository.save(roleFound);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('roles:delete')")
  public void delete(Long roleId) {
    Role roleFound = roleRepository.findById(roleId)
        .orElseThrow(() -> new RoleNotFoundException("There is no role with the provided ID."));
    roleFound.ensureNotSystemRole();
    if (userRepository.existsByRoleId(roleId)) {
      throw new RoleInUseException("There are users assigned to this role");
    }
    roleRepository.deleteById(roleId);
  }

  private Set<Permission> obtainPermissionsByIds(Set<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      return Collections.emptySet();
    }
    Set<Permission> permissions = permissionRepository.findAllByIdIn(ids);
    if (permissions.size() != ids.size()) {
      throw new PermissionNotFoundException(
          "One or more of the provided permission IDs do not exist.");
    }
    return permissions;
  }
}
