package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.repository;

import com.brunochafloque.gym_management_backend.user.application.result.UserSummaryResult;
import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.entity.UserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {

  Optional<UserEntity> findByEmail(String email);

  boolean existsByEmail(String email);

  boolean existsByUsername(String username);

  // Spring Data navega automáticamente la colección @ElementCollection roleIds
  boolean existsByRoleIdsContaining(Long roleId);

  @Query("""
      SELECT COUNT(DISTINCT u.id)
      FROM UserEntity u
      JOIN u.roleIds rId
      JOIN RoleEntity r ON r.id = rId
      WHERE u.active = true AND r.name = :roleName
      """)
  long countActiveUsersByRoleName(@Param("roleName") String roleName);

  @Query("""
      SELECT new com.brunochafloque.gym_management_backend.user.application.result.UserSummaryResult(
          u.id, u.name, u.username, u.email, u.active
      )
      FROM UserEntity u
      """)
  Page<UserSummaryResult> findAllSummaries(Pageable pageable);
}
