package com.commonsso.platform.repository;

import java.util.List;
import java.util.UUID;

public interface PrincipalRoleRepositoryCustom {

    List<String> findPermissionCodesByPrincipalId(UUID principalId);
}