package com.commonsso.platform.common.configuration.properties;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Getter
@Configuration
public class SecurityProperties {

    @Value("${security.issuer:http://localhost:8168}")
    private String securityIssuer;

    @Value("${security.jwk.private-key-location}")
    private Resource privateKeyLocation;

    @Value("${security.jwk.public-key-location}")
    private Resource publicKeyLocation;

    @Value("${security.jwk.key-id}")
    private String keyId;
}