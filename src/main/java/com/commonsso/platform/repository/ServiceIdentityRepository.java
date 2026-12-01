package com.commonsso.platform.repository;

import com.commonsso.platform.model.entity.ServiceIdentity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ServiceIdentityRepository extends JpaRepository<ServiceIdentity, UUID> {
    Optional<ServiceIdentity> findByServiceCode(String serviceCode);

    boolean existsByServiceCode(String serviceCode);
}
