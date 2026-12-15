package com.brunochafloque.gym_management_backend.member.application.command;

import com.brunochafloque.gym_management_backend.member.domain.model.DocumentType;
import java.time.LocalDate;

public record UpdateMemberCommand(DocumentType documentType, String documentNumber,
                                  String firstName, String lastName, String email, String phone,
                                  LocalDate birthDate, String address, String emergencyContact,
                                  Boolean active) {

}
