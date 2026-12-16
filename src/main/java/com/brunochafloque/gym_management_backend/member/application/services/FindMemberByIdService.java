package com.brunochafloque.gym_management_backend.member.application.services;

import com.brunochafloque.gym_management_backend.member.application.exception.MemberNotFoundException;
import com.brunochafloque.gym_management_backend.member.application.port.in.FindMemberByIdUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.out.MemberRepository;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindMemberByIdService implements FindMemberByIdUseCase {

  private final MemberRepository memberRepository;

  public FindMemberByIdService(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAuthority('users:read')")
  public Member execute(UUID memberId) {
    return memberRepository.findMemberById(memberId)
        .orElseThrow(() -> new MemberNotFoundException(memberId));
  }
}
