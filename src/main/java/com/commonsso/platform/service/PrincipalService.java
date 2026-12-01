package com.commonsso.platform.service;

import com.commonsso.platform.model.entity.Principal;

import java.util.UUID;

public interface PrincipalService {

    Principal createPrincipal(String principalType);

    Principal getPrincipal(UUID id);

    Principal updateStatus(UUID id, String status);
}