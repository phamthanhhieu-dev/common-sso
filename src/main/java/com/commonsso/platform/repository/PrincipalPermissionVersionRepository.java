package com.commonsso.platform.repository;

import com.commonsso.platform.model.entity.PrincipalPermissionVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PrincipalPermissionVersionRepository extends JpaRepository<PrincipalPermissionVersion, UUID> {
}
