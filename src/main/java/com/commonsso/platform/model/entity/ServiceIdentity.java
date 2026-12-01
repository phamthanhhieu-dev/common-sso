package com.commonsso.platform.model.entity;

import com.commonsso.platform.common.constant.Const;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "service_identity",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_service_identity_principal", columnNames = "principal_id"),
                @UniqueConstraint(name = "uk_service_identity_code", columnNames = "service_code")
        }
)
public class ServiceIdentity extends BaseEntity {

    @OneToOne(optional = false)
    @JoinColumn(name = "principal_id", nullable = false)
    private Principal principal;

    @Column(name = "service_code", nullable = false, length = 100)
    private String serviceCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 20)
    private String status = Const.Status.ACTIVE;
}
