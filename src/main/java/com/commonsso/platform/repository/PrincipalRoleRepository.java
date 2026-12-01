package com.commonsso.platform.repository;

import com.commonsso.platform.model.entity.PrincipalRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PrincipalRoleRepository extends JpaRepository<PrincipalRole, UUID>, PrincipalRoleRepositoryCustom {
}
