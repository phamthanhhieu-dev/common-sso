package com.commonsso.platform.service.impl;

import com.commonsso.platform.common.exception.LogicException;
import com.commonsso.platform.model.dto.security.ServiceOAuthClientDTO;
import com.commonsso.platform.model.entity.ServiceIdentity;
import com.commonsso.platform.model.entity.ServiceOAuthClient;
import com.commonsso.platform.repository.ServiceOAuthClientRepository;
import com.commonsso.platform.service.ServiceIdentityService;
import com.commonsso.platform.service.ServiceOAuthClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServiceOAuthClientServiceImpl implements ServiceOAuthClientService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final ServiceOAuthClientRepository serviceOAuthClientRepository;
    private final ServiceIdentityService serviceIdentityService;
    private final RegisteredClientRepository registeredClientRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public ServiceOAuthClientDTO createClient(String serviceCode) {
        ServiceIdentity serviceIdentity = serviceIdentityService.getServiceIdentityByServiceCode(serviceCode);

        if (serviceOAuthClientRepository.existsByServiceIdentity_Id(serviceIdentity.getId())) {
            throw new LogicException("CSOC_00001", "service.oauth.client.exists");
        }

        String clientId = serviceIdentity.getServiceCode().toLowerCase();
        String clientSecret = generateClientSecret();

        RegisteredClient registeredClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(clientId)
                .clientSecret(passwordEncoder.encode(clientSecret))
                .clientName(serviceIdentity.getName())
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .scope("service")
                .clientSettings(ClientSettings.builder()
                        .requireAuthorizationConsent(false)
                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(5))
                        .build())
                .build();

        registeredClientRepository.save(registeredClient);

        ServiceOAuthClient serviceOAuthClient = new ServiceOAuthClient();
        serviceOAuthClient.setServiceIdentity(serviceIdentity);
        serviceOAuthClient.setRegisteredClientId(registeredClient.getId());

        serviceOAuthClientRepository.save(serviceOAuthClient);

        return new ServiceOAuthClientDTO(clientId, clientSecret);
    }

    private String generateClientSecret() {
        byte[] secret = new byte[32];
        SECURE_RANDOM.nextBytes(secret);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(secret);
    }
}
