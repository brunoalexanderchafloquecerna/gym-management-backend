package com.brunochafloque.gym_management_backend.user.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.ConflictException;

public class RoleConflictException extends ConflictException {

  public RoleConflictException(String message) {
    super("ROLE-CONFLICT", message);
  }
}
