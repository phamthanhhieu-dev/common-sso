package com.commonsso.platform.service.impl;

import com.commonsso.platform.common.constant.Const;
import com.commonsso.platform.common.exception.LogicException;
import com.commonsso.platform.model.entity.Principal;
import com.commonsso.platform.repository.PrincipalRepository;
import com.commonsso.platform.service.PrincipalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PrincipalServiceImpl implements PrincipalService {

    private final PrincipalRepository principalRepository;

    @Transactional
    public Principal createPrincipal(String principalType) {
        if (!Const.Common.USER.equals(principalType) && !Const.Common.SERVICE.equals(principalType)) {
            throw new LogicException("CPP_00001", "principal.type.invalid");
        }

        Principal principal = new Principal();
        principal.setPrincipalType(principalType);
        principal.setStatus(Const.Status.ACTIVE);

        return principalRepository.save(principal);
    }

    public Principal getPrincipal(UUID id) {
        return principalRepository.findById(id)
                .orElseThrow(() -> new LogicException("GPP_00001", "principal.not.found"));
    }

    @Transactional
    public Principal updateStatus(UUID id, String status) {
        if (!Const.Status.ACTIVE.equals(status)
                && !Const.Status.DISABLED.equals(status)
                && !Const.Status.LOCKED.equals(status)) {
            throw new LogicException("USP_00001", "principal.status.invalid");
        }

        Principal principal = getPrincipal(id);
        principal.setStatus(status);

        return principalRepository.save(principal);
    }
}