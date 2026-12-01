package com.commonsso.platform.repository;

import com.commonsso.platform.model.entity.Principal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PrincipalRepository extends JpaRepository<Principal, UUID> {

    Optional<Principal> findByIdAndStatus(UUID id, String status);
}