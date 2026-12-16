package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.out.persistence.adapter;

import com.brunochafloque.gym_management_backend.member.application.port.out.MemberRepository;
import com.brunochafloque.gym_management_backend.member.domain.model.DocumentType;
import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.out.persistence.mapper.MemberPersistenceMapper;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.out.persistence.repository.MemberJpaRepository;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.shared.infrastructure.pagination.SpringPaginationMapper;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class MemberRepositoryAdapter implements MemberRepository {

  private final MemberJpaRepository memberJpaRepository;

  private final MemberPersistenceMapper memberPersistenceMapper;

  public MemberRepositoryAdapter(MemberJpaRepository memberJpaRepository,
      MemberPersistenceMapper memberPersistenceMapper) {
    this.memberJpaRepository = memberJpaRepository;
    this.memberPersistenceMapper = memberPersistenceMapper;
  }

  @Override
  public Optional<Member> findMemberById(UUID memberId) {
    return memberJpaRepository.findById(memberId).map(memberPersistenceMapper::toDomain);
  }

  @Override
  public PageResult<Member> findAll(PageQuery pageQuery) {
    return SpringPaginationMapper.toPageResult(
        memberJpaRepository.findAll(SpringPaginationMapper.toPageable(pageQuery))
            .map(memberPersistenceMapper::toDomain));
  }

  @Override
  public PageResult<Member> findAllBySearchName(String searchName, PageQuery pageQuery) {
    return SpringPaginationMapper.toPageResult(memberJpaRepository.findAllBySearchName(searchName,
        SpringPaginationMapper.toPageable(pageQuery)).map(memberPersistenceMapper::toDomain));
  }

  @Override
  public Member save(Member member) {
    return memberPersistenceMapper.toDomain(
        memberJpaRepository.save(memberPersistenceMapper.toEntity(member)));
  }

  @Override
  public boolean existsByDocument(DocumentType documentType, String documentNumber) {
    return memberJpaRepository.existsByDocumentTypeAndDocumentNumber(documentType, documentNumber);
  }

  @Override
  public boolean existsActiveMemberById(UUID memberId) {
    return memberJpaRepository.existsByIdAndActiveTrue(memberId);
  }

  @Override
  public void deleteMemberById(UUID memberId) {
    memberJpaRepository.deleteById(memberId);
  }
}
