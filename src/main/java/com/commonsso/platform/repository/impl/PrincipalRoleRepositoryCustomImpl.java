package com.commonsso.platform.repository.impl;

import com.commonsso.platform.repository.PrincipalRoleRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class PrincipalRoleRepositoryCustomImpl implements PrincipalRoleRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<String> findPermissionCodesByPrincipalId(UUID principalId) {
        return entityManager.createQuery("""
                        SELECT DISTINCT p.code
                        FROM PrincipalRole pr
                        JOIN pr.role r
                        JOIN RolePermission rp ON rp.role = r
                        JOIN rp.permission p
                        WHERE pr.principal.id = :principalId
                            AND r.enabled = true
                            AND p.enabled = true
                        """, String.class)
                .setParameter("principalId", principalId)
                .getResultList();
    }
}