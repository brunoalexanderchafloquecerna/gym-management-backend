package com.brunochafloque.gym_management_backend.user.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.ApplicationException;

public class UserArgumentException extends ApplicationException {

  public UserArgumentException(String code, String message) {
    super(code, message);
  }
}
