package com.brunochafloque.gym_management_backend.user.application.port.in.session;

public interface LogoutSessionUseCase {

  void execute(String refreshToken);
}
