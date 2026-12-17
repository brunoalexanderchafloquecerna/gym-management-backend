package com.brunochafloque.gym_management_backend.user.application.port.in.user;

import java.util.UUID;

public interface UpdateUserPasswordUseCase {

  void resetPassword(UUID userId, String newPassword);

  void changeOwnPassword(String currentPassword, String newPassword);
}
