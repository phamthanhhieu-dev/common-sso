package com.commonsso.platform.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "security_permission",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_security_permission_code",
                columnNames = "code"
        )
)
public class Permission extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String code;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "resource_domain", nullable = false, length = 100)
    private String resourceDomain;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean enabled = true;
}
