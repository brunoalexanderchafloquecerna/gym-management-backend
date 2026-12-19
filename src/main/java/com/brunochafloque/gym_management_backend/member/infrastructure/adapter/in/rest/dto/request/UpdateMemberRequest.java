package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.in.rest.dto.request;

import com.brunochafloque.gym_management_backend.member.domain.model.DocumentType;
import com.brunochafloque.gym_management_backend.member.utils.MemberConstants;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateMemberRequest(
    @Schema(description = "The type of the member's document (DNI or PASSPORT)", example = "DNI") @Size(max = 15) DocumentType documentType,
    @Schema(description = "The number of the member's document", example = "12345678") @Size(max = 15) String documentNumber,
    @Schema(description = "The first name of the member", example = "John") @NotBlank @Size(max = 100) String firstName,
    @Schema(description = "The last name of the member", example = "Doe") @NotBlank @Size(max = 100) String lastName,
    @Schema(description = "The email address of the member", example = "john.doe@example.com") @Email @Size(max = 100) String email,
    @Schema(description = "The phone number of the member", example = "+51 912345678") @Pattern(regexp = MemberConstants.PHONE_REGEX, message = "The phone number must be a valid Peruvian number.") @Size(max = 15) String phone,
    @Schema(description = "The birth date of the member", example = "01-01-1990") @JsonFormat(pattern = MemberConstants.DATE_FORMAT) LocalDate birthDate,
    @Schema(description = "The member's address", example = "Jr. Los Nogales 520 - San Agustin") String address,
    @Schema(description = "The member's emergency contact", example = "987654321 - emergency.contact@email.com - Hana Doe - Esposa") String emergencyContact,
    @Schema(description = "The indicator of whether the member is active (true or false)", example = "true") Boolean active) {

}
