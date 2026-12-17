package com.brunochafloque.gym_management_backend.user.application.services;

import com.brunochafloque.gym_management_backend.shared.utils.EmailUtils;
import com.brunochafloque.gym_management_backend.user.application.exception.InvalidCredentialsException;
import com.brunochafloque.gym_management_backend.user.application.exception.InvalidSessionException;
import com.brunochafloque.gym_management_backend.user.application.port.in.session.AuthenticateUserUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.session.LogoutSessionUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.in.session.RefreshSessionUseCase;
import com.brunochafloque.gym_management_backend.user.application.port.out.PasswordHasher;
import com.brunochafloque.gym_management_backend.user.application.port.out.PermissionRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.RoleRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.SessionRepository;
import com.brunochafloque.gym_management_backend.user.application.port.out.TokenLifetimes;
import com.brunochafloque.gym_management_backend.user.application.port.out.TokenProvider;
import com.brunochafloque.gym_management_backend.user.application.port.out.UserRepository;
import com.brunochafloque.gym_management_backend.user.application.result.AuthenticationResult;
import com.brunochafloque.gym_management_backend.user.application.result.UserAuthResult;
import com.brunochafloque.gym_management_backend.user.domain.model.Permission;
import com.brunochafloque.gym_management_backend.user.domain.model.Role;
import com.brunochafloque.gym_management_backend.user.domain.model.Session;
import com.brunochafloque.gym_management_backend.user.domain.model.User;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionManagementService implements AuthenticateUserUseCase, RefreshSessionUseCase,
    LogoutSessionUseCase {

  private final SessionRepository sessionRepository;

  private final UserRepository userRepository;

  private final RoleRepository roleRepository;

  private final PermissionRepository permissionRepository;

  private final PasswordHasher passwordHasher;

  private final TokenLifetimes tokenLifetimes;

  private final TokenProvider tokenProvider;

  private final String dummyPasswordHash;


  public SessionManagementService(SessionRepository sessionRepository,
      UserRepository userRepository, RoleRepository roleRepository,
      PermissionRepository permissionRepository, PasswordHasher passwordHasher,
      TokenLifetimes tokenLifetimes, TokenProvider tokenProvider) {
    this.sessionRepository = sessionRepository;
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
    this.permissionRepository = permissionRepository;
    this.passwordHasher = passwordHasher;
    this.tokenLifetimes = tokenLifetimes;
    this.tokenProvider = tokenProvider;
    this.dummyPasswordHash = passwordHasher.hash(UUID.randomUUID().toString());
  }

  @Override
  @Transactional
  public AuthenticationResult authenticate(String email, String password) {
    Optional<User> candidateUser = userRepository.findByEmail(EmailUtils.normalizeEmail(email));
    if (candidateUser.isEmpty() || !candidateUser.get().isActive()) {
      passwordHasher.matches(password, dummyPasswordHash);
      throw new InvalidCredentialsException();
    }
    User user = candidateUser.get();
    if (!passwordHasher.matches(password, user.getPasswordHash())) {
      throw new InvalidCredentialsException();
    }
    UserAuthResult userAuthResult = this.loadUserAuthResult(user);
    return issueSession(userAuthResult);
  }

  @Override
  @Transactional
  public void logout(String refreshToken) {
    sessionRepository.findByRefreshTokenHash(tokenProvider.hashRefreshToken(refreshToken))
        .map(session -> {
          session.revoke();
          return sessionRepository.save(session);
        }).orElseThrow(InvalidSessionException::new);
  }

  @Override
  @Transactional
  public AuthenticationResult refresh(String refreshToken) {
    Session session = sessionRepository.findByRefreshTokenHash(
        tokenProvider.hashRefreshToken(refreshToken)).orElseThrow(InvalidSessionException::new);
    if (!session.canRefreshAt()) {
      throw new InvalidSessionException();
    }
    User user = userRepository.findById(session.getUserId()).filter(User::isActive)
        .orElseThrow(InvalidSessionException::new);
    UserAuthResult userAuthResult = this.loadUserAuthResult(user);
    return rotateSession(userAuthResult, session);
  }

  private UserAuthResult loadUserAuthResult(User user) {
    if (user.getRoleIds().isEmpty()) {
      return new UserAuthResult(user.getId(), user.getName(), user.getUsername(), user.getEmail(),
          Set.of(), Set.of());
    }
    Set<Role> roles = roleRepository.findAllByIds(user.getRoleIds());
    Set<String> roleNames = roles.stream().map(Role::getName).collect(Collectors.toSet());
    Set<Long> allPermissionIds = roles.stream().flatMap(role -> role.getPermissionsIds().stream())
        .collect(Collectors.toSet());
    Set<String> permissionCodes = allPermissionIds.isEmpty() ? Set.of()
        : permissionRepository.findAllByIdIn(allPermissionIds).stream().map(Permission::getCode)
            .collect(Collectors.toSet());
    return new UserAuthResult(user.getId(), user.getName(), user.getUsername(), user.getEmail(),
        roleNames, permissionCodes);
  }

  private AuthenticationResult issueSession(UserAuthResult userAuthResult) {
    LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
    LocalDateTime accessTokenExpiresAt = now.plus(tokenLifetimes.accessTokenLifetime());
    LocalDateTime refreshTokenExpiresAt = now.plus(tokenLifetimes.refreshTokenLifetime());
    String accessToken = tokenProvider.issueAccessToken(userAuthResult, now, accessTokenExpiresAt);
    String refreshToken = tokenProvider.generateRefreshToken();
    Session session = Session.create(userAuthResult.id(),
        tokenProvider.hashRefreshToken(refreshToken), refreshTokenExpiresAt);
    sessionRepository.save(session);
    return new AuthenticationResult(accessToken, refreshToken, accessTokenExpiresAt,
        session.getRefreshTokenExpiresAt());
  }

  private AuthenticationResult rotateSession(UserAuthResult userAuthResult, Session session) {
    LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
    LocalDateTime newAccessTokenExpiresAt = now.plus(tokenLifetimes.accessTokenLifetime());
    LocalDateTime newRefreshTokenExpiresAt = now.plus(tokenLifetimes.refreshTokenLifetime());
    String newAccessToken = tokenProvider.issueAccessToken(userAuthResult, now,
        newAccessTokenExpiresAt);
    String newRefreshToken = tokenProvider.generateRefreshToken();
    session.rotateRefreshToken(tokenProvider.hashRefreshToken(newRefreshToken),
        newRefreshTokenExpiresAt);
    sessionRepository.save(session);
    return new AuthenticationResult(newAccessToken, newRefreshToken, newAccessTokenExpiresAt,
        session.getRefreshTokenExpiresAt());
  }
}
