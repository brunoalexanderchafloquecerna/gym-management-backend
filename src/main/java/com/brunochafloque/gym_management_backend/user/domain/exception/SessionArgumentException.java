package com.brunochafloque.gym_management_backend.user.domain.exception;

import com.brunochafloque.gym_management_backend.shared.domain.exception.DomainException;

public class SessionArgumentException extends DomainException {

  public SessionArgumentException(String message) {
    super("SESSION-ARGUMENT", message);
  }
}
