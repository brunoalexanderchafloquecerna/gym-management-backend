package com.brunochafloque.gym_management_backend.member.application.services;

import com.brunochafloque.gym_management_backend.member.application.command.UpdateMemberCommand;
import com.brunochafloque.gym_management_backend.member.application.exception.MemberAlreadyExistsException;
import com.brunochafloque.gym_management_backend.member.application.exception.MemberNotFoundException;
import com.brunochafloque.gym_management_backend.member.application.port.in.UpdateMemberUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.out.MemberRepository;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateMemberService implements UpdateMemberUseCase {

  private final MemberRepository memberRepository;

  public UpdateMemberService(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update')")
  public Member execute(UUID memberId, UpdateMemberCommand command) {
    Member memberFound = memberRepository.findMemberById(memberId)
        .orElseThrow(() -> new MemberNotFoundException(memberId));
    if (command.documentNumber() != null && command.documentType() != null) {
      if (!memberFound.getDocumentType().equals(command.documentType())
          || !memberFound.getDocumentNumber().equals(command.documentNumber())) {
        if (memberRepository.existsByDocument(command.documentType(), command.documentNumber())) {
          throw new MemberAlreadyExistsException(command.documentType().name(),
              command.documentNumber());
        }
      }
    }
    memberFound.updateInformation(command.documentType(), command.documentNumber(),
        command.firstName(), command.lastName(), command.email(), command.phone(),
        command.birthDate(), command.address(), command.emergencyContact());
    return memberRepository.save(memberFound);
  }
}
