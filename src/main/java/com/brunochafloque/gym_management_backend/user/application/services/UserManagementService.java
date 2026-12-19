package com.brunochafloque.gym_management_backend.user.application.services;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.shared.application.port.out.CurrentUserProvider;
import com.brunochafloque.gym_management_backend.shared.utils.EmailUtils;
import com.brunochafloque.gym_management_backend.shared.utils.GeneralConstants;
import com.brunochafloque.gym_management_backend.user.application.command.CreateUserCommand;
import com.brunochafloque.gym_management_backend.user.application.command.UpdateUserInformationCommand;
import com.brunochafloque.gym_management_backend.user.application.exception.RoleNotFoundException;
import com.brunochafloque.gym_management_backend.user.application.exception.UserArgumentException;
import com.brunochafloque.gym_management_backend.user.application.exception.UserConflictException;
import com.brunochafloque.gym_management_backend.user.application.exception.UserNotFoundException;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.CreateUserUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.FindAllUsersUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.FindUserWithRoleDetailsByIdUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.ToggleUserStatusUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.UpdateUserInformationUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.UpdateUserPasswordUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.UpdateUserRolesUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.out.PasswordHasher;
import com.brunochafloque.gym_management_backend.user.application.port.out.RoleRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.SessionRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.UserRepository;
import com.brunochafloque.gym_management_backend.user.application.result.UserDetailResult;
import com.brunochafloque.gym_management_backend.user.application.result.UserSummaryResult;
import com.brunochafloque.gym_management_backend.user.application.validation.PasswordPolicy;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import com.brunochafloque.gym_management_backend.user.domain.model.Session;
import com.brunochafloque.gym_management_backend.user.domain.model.User;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementService implements CreateUserUseCase, FindUserWithRoleDetailsByIdUseCase,
    FindAllUsersUseCase, UpdateUserInformationUseCase, UpdateUserPasswordUseCase,
    ToggleUserStatusUseCase, UpdateUserRolesUseCase {

  private final UserRepository userRepository;

  private final RoleRepository roleRepository;

  private final PasswordPolicy passwordPolicy;

  private final PasswordHasher passwordHasher;

  private final SessionRepository sessionRepository;

  private final CurrentUserProvider currentUserProvider;

  public UserManagementService(UserRepository userRepository, RoleRepository roleRepository,
      PasswordPolicy passwordPolicy, PasswordHasher passwordHasher,
      SessionRepository sessionRepository, CurrentUserProvider currentUserProvider) {
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
    this.passwordPolicy = passwordPolicy;
    this.passwordHasher = passwordHasher;
    this.sessionRepository = sessionRepository;
    this.currentUserProvider = currentUserProvider;
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:create')")
  public User create(CreateUserCommand command) {
    passwordPolicy.validate(command.password());
    Set<Role> roles = this.obtainRolesByIds(command.roleIds());
    boolean isNewSuperAdminUser = this.verifyIsSuperAdmin(roles);
    if (isNewSuperAdminUser && !currentUserProvider.isSuperAdmin()) {
      throw new UserConflictException(
          "You do not have the permissions to create a super admin user.");
    }
    Set<Long> validatedRolesIds = roles.stream().map(Role::getId).collect(Collectors.toSet());
    String normalizedNewEmail = EmailUtils.normalizeEmail(command.email());
    if (userRepository.existsByEmail(normalizedNewEmail)) {
      throw new UserArgumentException("EMAIL-ARGUMENT", "A user with that email already exists");
    }
    if (userRepository.existsByUsername(command.username())) {
      throw new UserArgumentException("USERNAME-ARGUMENT",
          "A user with that username already exists");
    }
    User newUser = User.create(command.name(), command.username(), normalizedNewEmail,
        passwordHasher.hash(command.password()), validatedRolesIds);
    return userRepository.save(newUser);
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAuthority('users:read') or #userId.toString() == authentication.name")
  public UserDetailResult findWithRoleDetailsById(UUID userId) {
    return userRepository.findByIdWithRoleDetails(userId).orElseThrow(UserNotFoundException::new);
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAuthority('users:read')")
  public PageResult<UserSummaryResult> findAll(PageQuery pageQuery) {
    return userRepository.findAll(pageQuery);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update') or #userId.toString() == authentication.name")
  public User updateInformation(UUID userId, UpdateUserInformationCommand command) {
    User userFound = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    this.ensureCanManageUserSuperAdmin(userFound.getRoleIds());
    String normalizedNewEmail = EmailUtils.normalizeEmail(command.email());
    if (!normalizedNewEmail.equals(userFound.getEmail()) && userRepository.existsByEmail(
        normalizedNewEmail)) {
      throw new UserArgumentException("EMAIL-ARGUMENT", "A user with that email already exists");
    }
    if (!command.username().equals(userFound.getUsername()) && userRepository.existsByUsername(
        command.username())) {
      throw new UserArgumentException("USERNAME-ARGUMENT",
          "A user with that username already exists");
    }
    userFound.updateInformation(command.name(), command.username(), normalizedNewEmail);
    return userRepository.save(userFound);
  }

  @Override
  @Transactional
  public void changeOwnPassword(String currentPassword, String newPassword) {
    passwordPolicy.validate(newPassword);
    User userFound = userRepository.findById(currentUserProvider.getCurrentUserId())
        .orElseThrow(UserNotFoundException::new);
    if (!passwordHasher.matches(currentPassword, userFound.getPasswordHash())) {
      throw new UserArgumentException("PASSWORD-NOT-MATCH", "The old password does not match.");
    }
    userFound.changePassword(passwordHasher.hash(newPassword));
    userRepository.save(userFound);
    this.revokeSessions(userFound.getId());
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update')")
  public void resetPassword(UUID userId, String newPassword) {
    passwordPolicy.validate(newPassword);
    User userFound = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    this.ensureCanManageUserSuperAdmin(userFound.getRoleIds());
    userFound.changePassword(passwordHasher.hash(newPassword));
    userRepository.save(userFound);
    this.revokeSessions(userId);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update')")
  public User activate(UUID userId) {
    User userFound = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    this.ensureCanManageUserSuperAdmin(userFound.getRoleIds());
    userFound.activate();
    return userRepository.save(userFound);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:delete')")
  public User deactivate(UUID userId) {
    if (currentUserProvider.getCurrentUserId().equals(userId)) {
      throw new UserConflictException("You cannot remove yourself from the system.");
    }
    User userFound = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    boolean userFoundIsSuperAdmin = this.verifyIsSuperAdmin(this.obtainRolesByIds(userFound.getRoleIds()));
    if (userFoundIsSuperAdmin) {
      if (!currentUserProvider.isSuperAdmin()) {
        throw new UserConflictException(
            "You do not have the privileges to modify or delete a system role.");
      }
      if (userRepository.countActiveUsersByRoleName(GeneralConstants.SYSTEM_ROLE_NAME) <= 1) {
        throw new UserConflictException("You cannot delete the only super admin in the system.");
      }
    }
    userFound.deactivate();
    this.revokeSessions(userFound.getId());
    return userRepository.save(userFound);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update')")
  public User updateRoles(UUID userId, Set<Long> roleIds) {
    User userFound = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    boolean userFoundIsSuperAdmin = this.verifyIsSuperAdmin(this.obtainRolesByIds(userFound.getRoleIds()));
    boolean userModifyingIsSuperAdmin = currentUserProvider.isSuperAdmin();
    if (userFoundIsSuperAdmin && !userModifyingIsSuperAdmin) {
        throw new UserConflictException(
            "You do not have the privileges to modify or delete a super admin user.");
    }
    Set<Role> roles = this.obtainRolesByIds(roleIds);
    boolean newRolesIncludeSuperAdmin = this.verifyIsSuperAdmin(roles);
    if (userFoundIsSuperAdmin
        && userRepository.countActiveUsersByRoleName(GeneralConstants.SYSTEM_ROLE_NAME) <= 1
        && !newRolesIncludeSuperAdmin) {
      throw new UserConflictException(
          "You cannot remove the super admin role from the last user with that permission.");
    }
    if (newRolesIncludeSuperAdmin && !userModifyingIsSuperAdmin) {
      throw new UserConflictException(
          "You do not have the necessary privileges to assign the super administrator role.");
    }
    Set<Long> validatedRolesIds = roles.stream().map(Role::getId).collect(Collectors.toSet());
    userFound.updateRoles(validatedRolesIds);
    this.revokeSessions(userId);
    return userRepository.save(userFound);
  }

  private void ensureCanManageUserSuperAdmin(Set<Long> rolesIds) {
    boolean userFoundIsSuperAdmin = this.verifyIsSuperAdmin(this.obtainRolesByIds(rolesIds));
    if (userFoundIsSuperAdmin && !currentUserProvider.isSuperAdmin()) {
      throw new UserConflictException(
          "You do not have the privileges to modify or delete a super admin user.");
    }
  }

  private Set<Role> obtainRolesByIds(Set<Long> rolesIds) {
    if (rolesIds == null || rolesIds.isEmpty()) {
      return Collections.emptySet();
    }
    Set<Role> roles = roleRepository.findAllByIds(rolesIds);
    if (roles.size() != rolesIds.size()) {
      throw new RoleNotFoundException("One or more specified roles do not exist.");
    }
    return roles;
  }

  private boolean verifyIsSuperAdmin(Set<Role> roles) {
    return !roles.isEmpty() && roles.stream()
        .anyMatch(role -> GeneralConstants.SYSTEM_ROLE_NAME.equals(role.getName()));
  }

  private void revokeSessions(UUID userId) {
    for (Session session : sessionRepository.findActiveByUserId(userId)) {
      session.revoke();
      sessionRepository.save(session);
    }
  }
}
