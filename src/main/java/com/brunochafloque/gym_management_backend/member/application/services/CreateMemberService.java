package com.brunochafloque.gym_management_backend.member.application.services;

import com.brunochafloque.gym_management_backend.member.application.command.CreateMemberCommand;
import com.brunochafloque.gym_management_backend.member.application.exception.MemberAlreadyExistsException;
import com.brunochafloque.gym_management_backend.member.application.port.in.CreateMemberUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.out.MemberRepository;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateMemberService implements CreateMemberUseCase {

  private final MemberRepository memberRepository;

  public CreateMemberService(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:create')")
  public Member execute(CreateMemberCommand command) {
    Member member = Member.create(command.documentType(), command.documentNumber(),
        command.firstName(), command.lastName(), command.email(), command.phone(),
        command.birthDate(), command.address(), command.emergencyContact());
    if (memberRepository.existsByDocument(member.getDocumentType(), member.getDocumentNumber())) {
      throw new MemberAlreadyExistsException(command.documentType().name(),
          command.documentNumber());
    }
    return memberRepository.save(member);
  }
}
