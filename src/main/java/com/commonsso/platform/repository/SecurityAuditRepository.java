package com.commonsso.platform.repository;

import com.commonsso.platform.model.entity.SecurityAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SecurityAuditRepository extends JpaRepository<SecurityAudit, UUID> {
}
