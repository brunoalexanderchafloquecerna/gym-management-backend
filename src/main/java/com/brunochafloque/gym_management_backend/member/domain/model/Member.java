package com.brunochafloque.gym_management_backend.member.domain.model;

import com.brunochafloque.gym_management_backend.member.domain.exception.MemberArgumentException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Member {

  private static final int MAX_DOCUMENT_FIELDS_LENGTH = 15;
  private static final int MAX_NAME_FIELDS_LENGTH = 50;
  private static final int MAX_EMAIL_LENGTH = 100;
  private static final int MAX_PHONE_LENGTH = 15;

  private final UUID id;
  private final int code;
  private DocumentType documentType;
  private String documentNumber;
  private String firstName;
  private String lastName;
  private String email;
  private String phone;
  private LocalDate birthDate;
  private String address;
  private String emergencyContact;
  private boolean active;
  private String deactivationReason;
  private final String searchName;
  private final UUID recordedBy;
  private final LocalDateTime createdAt;
  private final LocalDateTime updatedAt;

  private Member(UUID id, int code, DocumentType documentType, String documentNumber,
      String firstName, String lastName, String email, String phone, LocalDate birthDate,
      String address, String emergencyContact, boolean active, String deactivationReason,
      String searchName, UUID recordedBy, LocalDateTime createdAt, LocalDateTime updatedAt) {
    this.id = id;
    this.code = code;
    this.documentType = documentType;
    this.documentNumber = documentNumber;
    this.firstName = firstName;
    this.lastName = lastName;
    this.email = email;
    this.phone = phone;
    this.birthDate = birthDate;
    this.address = address;
    this.emergencyContact = emergencyContact;
    this.active = active;
    this.deactivationReason = deactivationReason;
    this.searchName = searchName;
    this.recordedBy = recordedBy;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  public static Member create(DocumentType documentType, String documentNumber, String firstName,
      String lastName, String email, String phone, LocalDate birthDate, String address,
      String emergencyContact) {
    validateRequiredFields(firstName, lastName);
    validateDocument(documentType, documentNumber);
    validateContactInformation(email, phone);
    return new Member(null, 0, documentType, documentNumber, firstName, lastName, email, phone,
        birthDate, address, emergencyContact, true, null, null, null, null, null);
  }

  public static Member restore(UUID id, int code, DocumentType documentType, String documentNumber,
      String firstName, String lastName, String email, String phone, LocalDate birthDate,
      String address, String emergencyContact, boolean active, String deactivationReason,
      String searchName, UUID recordedBy, LocalDateTime createdAt, LocalDateTime updatedAt) {
    return new Member(id, code, documentType, documentNumber, firstName, lastName, email, phone,
        birthDate, address, emergencyContact, active, deactivationReason, searchName, recordedBy,
        createdAt, updatedAt);
  }

  private static void validateContactInformation(String email, String phone) {
    if (phone != null && phone.length() > MAX_PHONE_LENGTH) {
      throw new MemberArgumentException(
          "Phone must not exceed " + MAX_PHONE_LENGTH + " characters");
    }
    if (email != null && email.length() > MAX_EMAIL_LENGTH) {
      throw new MemberArgumentException(
          "Email must not exceed " + MAX_EMAIL_LENGTH + " characters");
    }
  }

  private static void validateRequiredFields(String firstName, String lastName) {
    if (firstName == null || firstName.isBlank()) {
      throw new MemberArgumentException("FirstName must not be null or blank");
    }
    if (firstName.length() > MAX_NAME_FIELDS_LENGTH) {
      throw new MemberArgumentException(
          "FirstName must not exceed " + MAX_NAME_FIELDS_LENGTH + " characters");
    }
    if (lastName == null || lastName.isBlank()) {
      throw new MemberArgumentException("LastName must not be null or blank");
    }
    if (lastName.length() > MAX_NAME_FIELDS_LENGTH) {
      throw new MemberArgumentException(
          "LastName must not exceed " + MAX_NAME_FIELDS_LENGTH + " characters");
    }
  }

  private static void validateDocument(DocumentType documentType, String documentNumber) {
    if (documentNumber != null) {
      if (documentType == null) {
        throw new MemberArgumentException(
            "DocumentType must not be null or blank when the document number is provided.");
      }
      if (documentNumber.length() > MAX_DOCUMENT_FIELDS_LENGTH) {
        throw new MemberArgumentException(
            "DocumentNumber must not exceed " + MAX_DOCUMENT_FIELDS_LENGTH + " characters");
      }
      boolean isValid = switch (documentType) {
        case DNI -> documentNumber.matches("^\\d{8}$");
        case PASSPORT -> documentNumber.matches("^[a-zA-Z0-9]{6,12}$");
      };
      if (!isValid) {
        throw new MemberArgumentException(
            "Invalid document number for type: " + documentType.name());
      }
    }
  }

  public void updateInformation(DocumentType documentType, String documentNumber, String firstName,
      String lastName, String email, String phone, LocalDate birthDate, String address,
      String emergencyContact) {
    validateRequiredFields(firstName, lastName);
    validateDocument(documentType, documentNumber);
    validateContactInformation(email, phone);
    this.documentType = documentType;
    this.documentNumber = documentNumber;
    this.firstName = firstName;
    this.lastName = lastName;
    this.email = email;
    this.phone = phone;
    this.birthDate = birthDate;
    this.address = address;
    this.emergencyContact = emergencyContact;
  }

  public String getAddress() {
    return address;
  }

  public String getEmergencyContact() {
    return emergencyContact;
  }

  public void deactivate(String reason) {
    if (reason.isBlank()) {
      throw new MemberArgumentException("The reason must not be null or blank");
    }
    if (this.deactivationReason.isBlank()) {
      this.deactivationReason = reason + " - " + LocalDate.now();
    } else {
      this.deactivationReason += "; " + reason + " - " + LocalDate.now();
    }
    this.active = false;
  }

  public void activate() {
    this.active = true;
  }

  public UUID getId() {
    return id;
  }

  public int getCode() {
    return code;
  }

  public DocumentType getDocumentType() {
    return documentType;
  }

  public String getDocumentNumber() {
    return documentNumber;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  public LocalDate getBirthDate() {
    return birthDate;
  }

  public boolean isActive() {
    return active;
  }

  public String getDeactivationReason() {
    return deactivationReason;
  }

  public String getSearchName() {
    return searchName;
  }

  public UUID getRecordedBy() {
    return recordedBy;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }
}
