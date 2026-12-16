package com.brunochafloque.gym_management_backend.user.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.NotFoundException;

public class RoleNotFoundException extends NotFoundException {

  public RoleNotFoundException(String message) {
    super("ROLE-NOT-FOUND", message);
  }
}
