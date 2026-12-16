package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.out.persistence.entity;

import com.brunochafloque.gym_management_backend.member.domain.model.DocumentType;
import com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.out.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "members")
@Getter
@Setter
@NoArgsConstructor
public class MemberEntity extends AuditableEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(insertable = false, updatable = false)
  private int code;

  @Enumerated(EnumType.STRING)
  @Column(name = "document_type", length = 15)
  private DocumentType documentType;

  @Column(name = "document_number", length = 15)
  private String documentNumber;

  @Column(name = "first_name", nullable = false, length = 50)
  private String firstName;

  @Column(name = "last_name", nullable = false, length = 50)
  private String lastName;

  @Column(length = 100)
  private String email;

  @Column(length = 15)
  private String phone;

  @Column(name = "birth_date")
  private LocalDate birthDate;

  private String address;

  @Column(name = "emergency_contact")
  private String emergencyContact;

  private boolean active;

  @Column(name = "deactivation_reason")
  private String deactivationReason;

  @Column(name = "search_name", insertable = false, updatable = false)
  private String searchName;
}
