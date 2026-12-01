package com.commonsso.platform.model.entity;

import com.commonsso.platform.common.constant.Const;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "principal")
public class Principal extends BaseEntity {

    @Column(name = "principal_type", nullable = false, length = 20)
    private String principalType;

    @Column(nullable = false, length = 20)
    private String status = Const.Status.ACTIVE;
}
