package com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.out.security;

import com.brunochafloque.gym_management_backend.shared.application.exception.UnauthorizedException;
import com.brunochafloque.gym_management_backend.shared.application.port.out.CurrentUserProvider;
import com.brunochafloque.gym_management_backend.shared.utils.GeneralConstants;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SpringCurrentUserProvider implements CurrentUserProvider {

  @Override
  public Optional<UUID> findCurrentUserId() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
      return Optional.empty();
    }
    try {
      return Optional.of(UUID.fromString(auth.getName()));
    } catch (IllegalArgumentException e) {
      return Optional.empty();
    }
  }

  @Override
  public UUID getCurrentUserId() {
    return findCurrentUserId().orElseThrow(
        () -> new UnauthorizedException("UNAUTHENTICATED-USER", "No authenticated user found."));
  }

  @Override
  public boolean isSuperAdmin() {
    return hasRole(GeneralConstants.SYSTEM_ROLE_NAME);
  }

  @Override
  public boolean hasRole(String roleName) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null) {
      return false;
    }
    String expected = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
    return auth.getAuthorities().stream().anyMatch(a -> expected.equals(a.getAuthority()));
  }
}
