package com.commonsso.platform.service;

import com.commonsso.platform.model.dto.security.ServiceOAuthClientDTO;

public interface ServiceOAuthClientService {

    ServiceOAuthClientDTO createClient(String serviceCode);
}