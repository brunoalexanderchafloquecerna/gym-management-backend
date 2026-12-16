package com.brunochafloque.gym_management_backend.user.application.port.in.user;

import java.util.UUID;

public interface ChangeOwnPasswordUseCase {

  void changeOwnPassword(UUID authenticatedUserId, String currentPassword, String newPassword);
}
