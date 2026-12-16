package com.brunochafloque.gym_management_backend.user.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.NotFoundException;

public class PermissionNotFoundException extends NotFoundException {

  public PermissionNotFoundException(String message) {
    super("PERMISSION-NOT-FOUND", message);
  }
}
