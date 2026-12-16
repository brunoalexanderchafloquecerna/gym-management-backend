package com.brunochafloque.gym_management_backend.user.application.services;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.user.application.command.CreateUserCommand;
import com.brunochafloque.gym_management_backend.user.application.command.UpdateUserInformationCommand;
import com.brunochafloque.gym_management_backend.user.application.exception.RoleNotFoundException;
import com.brunochafloque.gym_management_backend.user.application.exception.UserArgumentException;
import com.brunochafloque.gym_management_backend.user.application.exception.UserConflictException;
import com.brunochafloque.gym_management_backend.user.application.exception.UserNotFoundException;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.ChangeOwnPasswordUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.CreateUserUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.FindAllUsersUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.FindUserByIdUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.ResetUserPasswordUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.ToggleUserStatusUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.user.UpdateInformationUserUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.out.PasswordHasher;
import com.brunochafloque.gym_management_backend.user.application.port.out.RoleRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.SessionRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.UserRepository;
import com.brunochafloque.gym_management_backend.user.application.validation.PasswordPolicy;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import com.brunochafloque.gym_management_backend.user.domain.model.Session;
import com.brunochafloque.gym_management_backend.user.domain.model.User;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserStatusManagementService implements CreateUserUseCase, FindUserByIdUseCase,
    FindAllUsersUseCase, UpdateInformationUserUseCase, ChangeOwnPasswordUseCase,
    ResetUserPasswordUseCase, ToggleUserStatusUseCase {

  private final UserRepository userRepository;

  private final RoleRepository roleRepository;

  private final PasswordPolicy passwordPolicy;

  private final PasswordHasher passwordHasher;

  private final SessionRepository sessionRepository;

  public UserStatusManagementService(UserRepository userRepository, RoleRepository roleRepository,
      PasswordPolicy passwordPolicy, PasswordHasher passwordHasher,
      SessionRepository sessionRepository) {
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
    this.passwordPolicy = passwordPolicy;
    this.passwordHasher = passwordHasher;
    this.sessionRepository = sessionRepository;
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:create')")
  public User create(CreateUserCommand command, UUID authenticatedUserId) {
    passwordPolicy.validate(command.password());
    Set<Role> roles = this.obtainRolesByIds(command.roleIds());
    User authenticatedUser = userRepository.findByIdWithRoles(authenticatedUserId)
        .orElseThrow(UserNotFoundException::new);
    if (!roles.isEmpty() && roles.stream().anyMatch(role -> "SUPER_ADMIN".equals(role.getName()))
        && !authenticatedUser.isSuperAdmin()) {
      throw new UserConflictException(
          "You do not have the permissions to create a super admin user.");
    }
    User newUser = User.create(command.name(), command.username(), command.email(),
        passwordHasher.hash(command.password()), roles);
    if (userRepository.existsByEmail(newUser.getEmail())) {
      throw new UserArgumentException("EMAIL-ARGUMENT", "A user with that email already exists");
    }
    if (userRepository.existsByUsername(newUser.getUsername())) {
      throw new UserArgumentException("USERNAME-ARGUMENT",
          "A user with that username already exists");
    }
    return userRepository.save(newUser);
  }

  @Override
  @Transactional(readOnly = true)
  public User findById(UUID userId) {
    return userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
  }

  @Override
  @Transactional(readOnly = true)
  public PageResult<User> findAll(PageQuery pageQuery) {
    return userRepository.findAll(pageQuery);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update') or #userId.toString() == authentication.name")
  public User update(UUID userId, UpdateUserInformationCommand command, UUID authenticatedUserId) {
    Set<Role> roles = this.obtainRolesByIds(command.roleIds());
    User userFound = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    User authenticatedUser = userRepository.findByIdWithRoles(authenticatedUserId)
        .orElseThrow(UserNotFoundException::new);
    if (userFound.isSuperAdmin() && !authenticatedUser.isSuperAdmin()) {
      throw new UserConflictException(
          "You do not have the permissions to modify a super admin user.");
    }
    if (!command.email().equals(userFound.getEmail()) && userRepository.existsByEmail(
        command.email())) {
      throw new UserArgumentException("EMAIL-ARGUMENT", "A user with that email already exists");
    }
    if (!command.username().equals(userFound.getUsername()) && userRepository.existsByUsername(
        command.username())) {
      throw new UserArgumentException("USERNAME-ARGUMENT",
          "A user with that username already exists");
    }
    userFound.updateInformation(command.name(), command.username(), command.email(), roles);
    return userRepository.save(userFound);
  }

  @Override
  @Transactional
  public void changeOwnPassword(UUID authenticatedUserId, String currentPassword,
      String newPassword) {
    passwordPolicy.validate(newPassword);
    User userFound = userRepository.findById(authenticatedUserId)
        .orElseThrow(UserNotFoundException::new);
    if (!passwordHasher.matches(currentPassword, userFound.getPasswordHash())) {
      throw new UserArgumentException("PASSWORD-NOT-MATCH", "The old password does not match.");
    }
    userFound.changePassword(passwordHasher.hash(newPassword));
    userRepository.save(userFound);
    this.revokeSessions(authenticatedUserId);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update')")
  public void resetPassword(UUID userId, String newPassword, UUID authenticatedUserId) {
    passwordPolicy.validate(newPassword);
    User userFound = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    User authenticatedUser = userRepository.findByIdWithRoles(authenticatedUserId)
        .orElseThrow(UserNotFoundException::new);
    if (userFound.isSuperAdmin() && !authenticatedUser.isSuperAdmin()) {
      throw new UserConflictException(
          "You do not have the permissions to modify a super admin user.");
    }
    userFound.changePassword(passwordHasher.hash(newPassword));
    userRepository.save(userFound);
    this.revokeSessions(userId);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update')")
  public User activate(UUID userId, UUID authenticatedUserId) {
    User userFound = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    User authenticatedUser = userRepository.findByIdWithRoles(authenticatedUserId)
        .orElseThrow(UserNotFoundException::new);
    if (userFound.isSuperAdmin() && !authenticatedUser.isSuperAdmin()) {
      throw new UserConflictException(
          "You do not have the permissions to modify a super admin user.");
    }
    userFound.activate();
    return userRepository.save(userFound);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:delete')")
  public User deactivate(UUID userId, UUID authenticatedUserId) {
    if (authenticatedUserId.equals(userId)) {
      throw new UserConflictException("You cannot remove yourself from the system.");
    }
    User userFound = userRepository.findByIdWithRoles(userId)
        .orElseThrow(UserNotFoundException::new);
    User authenticatedUser = userRepository.findByIdWithRoles(authenticatedUserId)
        .orElseThrow(UserNotFoundException::new);
    if (userFound.isSuperAdmin()) {
      if (!authenticatedUser.isSuperAdmin()) {
        throw new UserConflictException(
            "You do not have the privileges to modify or delete a SUPER_ADMIN.");
      }
      if (userRepository.countActiveUsersByRoleName("SUPER_ADMIN") <= 1) {
        throw new UserConflictException("You cannot delete the only super admin in the system.");
      }
    }
    return null;
  }

  private Set<Role> obtainRolesByIds(Set<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      return Collections.emptySet();
    }
    Set<Role> roles = roleRepository.findAllByIds(ids);
    if (roles.size() != ids.size()) {
      throw new RoleNotFoundException("One or more of the provided role IDs do not exist.");
    }
    return roles;
  }

  private void revokeSessions(UUID userId) {
    for (Session session : sessionRepository.findActiveByUserId(userId)) {
      session.revoke();
      sessionRepository.save(session);
    }
  }
}
