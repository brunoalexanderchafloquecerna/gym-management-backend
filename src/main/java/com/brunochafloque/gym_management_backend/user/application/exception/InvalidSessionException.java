package com.brunochafloque.gym_management_backend.user.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.UnauthorizedException;

public class InvalidSessionException extends UnauthorizedException {

  public InvalidSessionException() {
    super("INVALID-REFRESH-TOKEN", "Refresh token is invalid, expired, or revoked");
  }
}
