package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.out.persistence.mapper;

import com.brunochafloque.gym_management_backend.member.domain.model.Member;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.out.persistence.entity.MemberEntity;
import org.mapstruct.Mapper;

@Mapper
public interface MemberPersistenceMapper {

  MemberEntity toEntity(Member member);

  default Member toDomain(MemberEntity memberEntity) {
    return Member.restore(memberEntity.getId(), memberEntity.getCode(),
        memberEntity.getDocumentType(), memberEntity.getDocumentNumber(),
        memberEntity.getFirstName(), memberEntity.getLastName(), memberEntity.getEmail(),
        memberEntity.getPhone(), memberEntity.getBirthDate(), memberEntity.getAddress(),
        memberEntity.getEmergencyContact(), memberEntity.isActive(),
        memberEntity.getDeactivationReason(), memberEntity.getSearchName(),
        memberEntity.getRecordedBy(), memberEntity.getCreatedAt(), memberEntity.getUpdatedAt());
  }
}
