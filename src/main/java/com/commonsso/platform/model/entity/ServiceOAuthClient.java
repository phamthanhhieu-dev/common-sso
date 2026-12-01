package com.commonsso.platform.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "service_oauth_client",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_service_oauth_client", columnNames = "registered_client_id"),
                @UniqueConstraint(name = "uk_service_oauth_client_identity", columnNames = "service_identity_id")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceOAuthClient extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_identity_id", nullable = false)
    private ServiceIdentity serviceIdentity;

    @Column(name = "registered_client_id", nullable = false, length = 100)
    private String registeredClientId;
}
