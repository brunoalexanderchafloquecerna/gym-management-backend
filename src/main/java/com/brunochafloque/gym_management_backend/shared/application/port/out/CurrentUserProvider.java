package com.brunochafloque.gym_management_backend.shared.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface CurrentUserProvider {

  Optional<UUID> findCurrentUserId();

  UUID getCurrentUserId();

  boolean isSuperAdmin();

  boolean hasRole(String roleName);
}
