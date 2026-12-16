package com.brunochafloque.gym_management_backend.member.infrastructure.adapter.out.persistence.repository;

import com.brunochafloque.gym_management_backend.member.domain.model.DocumentType;
import com.brunochafloque.gym_management_backend.member.infrastructure.adapter.out.persistence.entity.MemberEntity;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberJpaRepository extends JpaRepository<MemberEntity, UUID> {

  boolean existsByDocumentTypeAndDocumentNumber(DocumentType documentType, String documentNumber);

  boolean existsByIdAndActiveTrue(UUID id);

  @Query(value = """
      SELECT *
      FROM members m
      WHERE similarity(m.search_name, LOWER(public.unaccent(BTRIM(:search)))) > 0.25
         OR m.search_name LIKE '%' || LOWER(public.unaccent(BTRIM(:search))) || '%'
      ORDER BY word_similarity(LOWER(public.unaccent(BTRIM(:search))), m.search_name) DESC,
               similarity(m.search_name, LOWER(public.unaccent(BTRIM(:search)))) DESC
      """, countQuery = """
      SELECT count(*)
      FROM members m
      WHERE similarity(m.search_name, LOWER(public.unaccent(BTRIM(:search)))) > 0.25
         OR m.search_name LIKE '%' || LOWER(public.unaccent(BTRIM(:search))) || '%'
      """, nativeQuery = true)
  Page<MemberEntity> findAllBySearchName(@Param("search") String search, Pageable pageable);
}
