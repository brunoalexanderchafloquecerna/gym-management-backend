package com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.repository;

import com.brunochafloque.gym_management_backend.user.infrastructure.adapter.out.persistence.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionJpaRepository extends JpaRepository<PermissionEntity, Long> {

  boolean existsByCode(String code);
}
