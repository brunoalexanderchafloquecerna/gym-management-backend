package com.brunochafloque.gym_management_backend.member.infrastructure.out.persistence.adapter;

import com.brunochafloque.gym_management_backend.member.application.port.out.MemberRepository;
import com.brunochafloque.gym_management_backend.member.domain.model.DocumentType;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class MemberRepositoryAdapter implements MemberRepository {

  @Override
  public Optional<Member> findMemberById(UUID id) {
    return Optional.empty();
  }

  @Override
  public PageResult<Member> findAll(PageQuery pageQuery) {
    return null;
  }

  @Override
  public PageResult<Member> findAllBySearchName(String searchName, PageQuery pageQuery) {
    return null;
  }

  @Override
  public Member save(Member member) {
    return null;
  }

  @Override
  public boolean existsByDocument(DocumentType documentType, String documentNumber) {
    return false;
  }

  @Override
  public boolean existsActiveMemberById(UUID id) {
    return false;
  }
}
