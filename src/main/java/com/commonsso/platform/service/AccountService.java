package com.commonsso.platform.service;

import com.commonsso.platform.model.entity.Account;

import java.util.UUID;

public interface AccountService {

    Account register(String username, String email, String displayName, String rawPassword);

    Account getAccount(UUID id);

    Account getByUsername(String username);

    Account verifyEmail(UUID accountId);

    Account updateStatus(UUID accountId, String status);
}