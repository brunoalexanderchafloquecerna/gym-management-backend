package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.response;

import com.brunochafloque.gym_management_backend.member.domain.model.DocumentType;
import com.brunochafloque.gym_management_backend.shared.utils.GeneralConstants;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record MemberResponse(UUID id, String code, DocumentType documentType, String documentNumber,
                             String firstName, String lastName, String email, String phone,
                             @JsonFormat(pattern = GeneralConstants.DATE_FORMAT) LocalDate birthDate,
                             String address, String emergencyContact, boolean active,
                             String deactivationReason, String searchName, UUID recordedBy,
                             LocalDateTime createdAt, LocalDateTime updatedAt) {

}
