package com.commonsso.platform.service;

import com.commonsso.platform.model.entity.ServiceIdentity;

import java.util.UUID;

public interface ServiceIdentityService {

    ServiceIdentity createServiceIdentity(String serviceCode, String name, String description);

    ServiceIdentity getServiceIdentity(UUID id);

    ServiceIdentity getServiceIdentityByServiceCode(String serviceCode);

    ServiceIdentity updateStatus(UUID id, String status);
}