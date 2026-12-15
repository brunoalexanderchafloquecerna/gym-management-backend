package com.brunochafloque.gym_management_backend.member.application.exception;

import com.brunochafloque.gym_management_backend.shared.application.exception.ApplicationException;

public class MemberAlreadyExistsException extends ApplicationException {

  public MemberAlreadyExistsException(String documentType, String documentNumber) {
    super("MEMBER-ALREADY-EXISTS",
        "Member with DocumentType: %s and DocumentNumber: %s already exists.".formatted(
            documentType, documentNumber));
  }
}
