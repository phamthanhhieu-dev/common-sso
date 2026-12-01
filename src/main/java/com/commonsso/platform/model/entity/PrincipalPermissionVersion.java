package com.commonsso.platform.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "principal_permission_version")
public class PrincipalPermissionVersion extends BaseEntity {

    @OneToOne(optional = false)
    @JoinColumn(name = "principal_id", nullable = false, unique = true)
    private Principal principal;

    @Column(nullable = false)
    private long version;
}