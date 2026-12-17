package com.brunochafloque.gym_management_backend.user.application.port.in.session;

import com.brunochafloque.gym_management_backend.user.application.result.AuthenticationResult;

public interface RefreshSessionUseCase {

  AuthenticationResult refresh(String refreshToken);
}
