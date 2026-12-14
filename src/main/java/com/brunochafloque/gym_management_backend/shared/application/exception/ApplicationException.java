package com.brunochafloque.gym_management_backend.shared.application.exception;

import lombok.Getter;

@Getter
public class ApplicationException extends RuntimeException {

  private final String code;

  public ApplicationException(String code, String message) {
    super(message);
    this.code = code;
  }
}
