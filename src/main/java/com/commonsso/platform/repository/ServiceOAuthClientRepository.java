package com.commonsso.platform.repository;

import com.commonsso.platform.model.entity.ServiceOAuthClient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ServiceOAuthClientRepository extends JpaRepository<ServiceOAuthClient, UUID> {
    Optional<ServiceOAuthClient> findByRegisteredClientId(String registeredClientId);

    boolean existsByServiceIdentity_Id(UUID serviceIdentityId);
}
