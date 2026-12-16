package com.brunochafloque.gym_management_backend.member.application.services;

import com.brunochafloque.gym_management_backend.member.application.exception.MemberNotFoundException;
import com.brunochafloque.gym_management_backend.member.application.port.in.ToggleMemberStatusUseCase;
import com.brunochafloque.gym_management_backend.member.application.port.out.MemberRepository;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ToggleMemberStatusService implements ToggleMemberStatusUseCase {

  private final MemberRepository memberRepository;

  public ToggleMemberStatusService(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update')")
  public Member activate(UUID memberId) {
    Member member = memberRepository.findMemberById(memberId)
        .orElseThrow(() -> new MemberNotFoundException(memberId));
    member.activate();
    return memberRepository.save(member);
  }

  @Override
  @Transactional
  @PreAuthorize("hasAuthority('users:update')")
  public Member deactivate(UUID memberId, String deactivateReason) {
    Member member = memberRepository.findMemberById(memberId)
        .orElseThrow(() -> new MemberNotFoundException(memberId));
    member.deactivate(deactivateReason);
    return memberRepository.save(member);
  }
}
