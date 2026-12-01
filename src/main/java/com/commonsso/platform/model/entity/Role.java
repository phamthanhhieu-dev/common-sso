package com.commonsso.platform.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "security_role",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_security_role_code",
                columnNames = "code"
        )
)
public class Role extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String code;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "role_type", nullable = false, length = 20)
    private String roleType;

    @Column(nullable = false)
    private boolean enabled = true;
}
