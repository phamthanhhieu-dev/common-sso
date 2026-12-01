package com.commonsso.platform.service.impl;

import com.commonsso.platform.common.constant.Const;
import com.commonsso.platform.common.exception.LogicException;
import com.commonsso.platform.model.entity.Principal;
import com.commonsso.platform.model.entity.ServiceIdentity;
import com.commonsso.platform.repository.ServiceIdentityRepository;
import com.commonsso.platform.service.PrincipalService;
import com.commonsso.platform.service.ServiceIdentityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServiceIdentityServiceImpl implements ServiceIdentityService {

    private final ServiceIdentityRepository serviceIdentityRepository;
    private final PrincipalService principalService;

    @Transactional
    public ServiceIdentity createServiceIdentity(String serviceCode, String name, String description) {
        if (serviceCode == null || serviceCode.isBlank() || name == null || name.isBlank()) {
            throw new LogicException("CSISI_00001", "service.identity.data.invalid");
        }

        serviceCode = serviceCode.trim().toUpperCase();
        name = name.trim();

        if (serviceIdentityRepository.existsByServiceCode(serviceCode)) {
            throw new LogicException("CSISI_00002", "service.identity.code.exists");
        }

        Principal principal = principalService.createPrincipal(Const.Common.SERVICE);

        ServiceIdentity serviceIdentity = new ServiceIdentity();
        serviceIdentity.setPrincipal(principal);
        serviceIdentity.setServiceCode(serviceCode);
        serviceIdentity.setName(name);
        serviceIdentity.setDescription(description);
        serviceIdentity.setStatus(Const.Status.ACTIVE);

        return serviceIdentityRepository.save(serviceIdentity);
    }

    public ServiceIdentity getServiceIdentity(UUID id) {
        return serviceIdentityRepository.findById(id)
                .orElseThrow(() -> new LogicException("GSISI_00001", "service.identity.not.found"));
    }

    public ServiceIdentity getServiceIdentityByServiceCode(String serviceCode) {
        if (serviceCode == null || serviceCode.isBlank()) {
            throw new LogicException("GSISI_00002", "service.identity.not.found");
        }

        return serviceIdentityRepository.findByServiceCode(serviceCode.trim().toUpperCase())
                .orElseThrow(() -> new LogicException("GSISI_00001", "service.identity.not.found"));
    }

    @Transactional
    public ServiceIdentity updateStatus(UUID id, String status) {
        if (!Const.Status.ACTIVE.equals(status) && !Const.Status.DISABLED.equals(status)) {
            throw new LogicException("USSI_00001", "service.identity.status.invalid");
        }

        ServiceIdentity serviceIdentity = getServiceIdentity(id);
        serviceIdentity.setStatus(status);
        principalService.updateStatus(serviceIdentity.getPrincipal().getId(), status);

        return serviceIdentityRepository.save(serviceIdentity);
    }
}