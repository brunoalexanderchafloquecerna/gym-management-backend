package com.brunochafloque.gym_management_backend.shared.application.exception;

import lombok.Getter;

@Getter
public class NotFoundException extends RuntimeException {

  private final String code;

  public NotFoundException(String code, String message) {
    super(message);
    this.code = code;
  }
}
