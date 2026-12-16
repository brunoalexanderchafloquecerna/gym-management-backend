package com.brunochafloque.gym_management_backend.user.domain.exception;

import com.brunochafloque.gym_management_backend.shared.domain.exception.DomainException;

public class PermissionArgumentException extends DomainException {

  public PermissionArgumentException(String message) {
    super("PERMISSION-ARGUMENT", message);
  }
}
