package com.brunochafloque.gym_management_backend.member.domain.exception;

import com.brunochafloque.gym_management_backend.shared.domain.exception.DomainException;

public class MemberArgumentException extends DomainException {

  public MemberArgumentException(String message) {
    super("MEMBER-ARGUMENT", message);
  }
}
