package com.brunochafloque.gym_management_backend.user.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.ConflictException;

public class RoleInUseException extends ConflictException {

  public RoleInUseException(String message) {
    super("ROLE-IN-USE", message);
  }
}
