package com.commonsso.platform.service;

import com.commonsso.platform.model.dto.security.AccountDTO;
import com.commonsso.platform.model.dto.security.AccountRegistrationRequestDTO;

import java.util.UUID;

public interface AccountService {

    AccountDTO register(AccountRegistrationRequestDTO accountRegistrationRequestDTO);

    AccountDTO getAccount(UUID id);

    AccountDTO getByUsername(String username);

    AccountDTO verifyEmail(UUID accountId);

    AccountDTO updateStatus(UUID accountId, String status);
}
