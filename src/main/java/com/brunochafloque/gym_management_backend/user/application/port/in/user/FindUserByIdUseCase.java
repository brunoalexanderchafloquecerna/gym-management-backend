package com.brunochafloque.gym_management_backend.user.application.port.in.user;

import com.brunochafloque.gym_management_backend.user.domain.model.User;
import java.util.UUID;

public interface FindUserByIdUseCase {

  User findById(UUID userId);
}
