package com.brunochafloque.gym_management_backend.user.application.port.in.user;

import com.brunochafloque.gym_management_backend.user.application.result.UserDetailResult;
import java.util.UUID;

public interface FindUserWithRoleDetailsByIdUseCase {

  UserDetailResult findWithRoleDetailsById(UUID userId);
}
