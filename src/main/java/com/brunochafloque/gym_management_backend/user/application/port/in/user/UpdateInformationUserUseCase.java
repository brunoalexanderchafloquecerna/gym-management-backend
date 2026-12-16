package com.brunochafloque.gym_management_backend.user.application.port.in.user;

import com.brunochafloque.gym_management_backend.user.application.command.UpdateUserInformationCommand;
import com.brunochafloque.gym_management_backend.user.domain.model.User;
import java.util.UUID;

public interface UpdateInformationUserUseCase {

  User update(UUID userId, UpdateUserInformationCommand command, UUID authenticatedUserId);
}
