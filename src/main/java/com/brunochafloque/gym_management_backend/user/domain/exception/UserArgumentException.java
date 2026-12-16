package com.brunochafloque.gym_management_backend.user.domain.exception;

import com.brunochafloque.gym_management_backend.shared.domain.exception.DomainException;

public class UserArgumentException extends DomainException {

  public UserArgumentException(String message) {
    super("USER-ARGUMENT", message);
  }
}
