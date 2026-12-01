package com.commonsso.platform.model.entity;

import com.commonsso.platform.common.constant.Const;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "account",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_account_principal", columnNames = "principal_id"),
                @UniqueConstraint(name = "uk_account_username", columnNames = "username"),
                @UniqueConstraint(name = "uk_account_email", columnNames = "email")
        }
)
public class Account extends BaseEntity {

    @OneToOne(optional = false)
    @JoinColumn(name = "principal_id", nullable = false)
    private Principal principal;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "display_name", length = 150)
    private String displayName;

    @Column(nullable = false, length = 30)
    private String status = Const.Status.PENDING_VERIFICATION;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;
}
