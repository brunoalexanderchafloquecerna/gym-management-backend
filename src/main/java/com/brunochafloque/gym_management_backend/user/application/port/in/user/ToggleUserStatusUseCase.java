package com.brunochafloque.gym_management_backend.user.application.port.in.user;

import com.brunochafloque.gym_management_backend.user.domain.model.User;
import java.util.UUID;

public interface ToggleUserStatusUseCase {

  User activate(UUID userId, UUID authenticatedUserId);

  User deactivate(UUID userId, UUID authenticatedUserId);
}
