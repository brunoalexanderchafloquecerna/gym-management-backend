package com.brunochafloque.gym_management_backend.user.application.port.in.user;

import java.util.UUID;

public interface ResetUserPasswordUseCase {

  void resetPassword(UUID userId, String newPassword, UUID authenticatedUserId);
}
