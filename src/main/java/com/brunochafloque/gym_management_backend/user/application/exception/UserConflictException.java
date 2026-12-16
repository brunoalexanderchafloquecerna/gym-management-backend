package com.brunochafloque.gym_management_backend.user.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.ConflictException;

public class UserConflictException extends ConflictException {

  public UserConflictException(String message) {
    super("USER-CONFLICT", message);
  }
}
