package com.brunochafloque.gym_management_backend.user.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.UnauthorizedException;

public class InvalidCredentialsException extends UnauthorizedException {

  public InvalidCredentialsException() {
    super("INVALID-CREDENTIALS", "Email or password is incorrect");
  }
}
