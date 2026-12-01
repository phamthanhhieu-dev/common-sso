package com.commonsso.platform.repository;

import com.commonsso.platform.model.entity.AccountCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AccountCredentialRepository extends JpaRepository<AccountCredential, UUID> {
    Optional<AccountCredential> findByAccountId(UUID accountId);

    boolean existsByAccountId(UUID accountId);
}
