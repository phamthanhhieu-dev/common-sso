package com.commonsso.platform.service;

import com.commonsso.platform.model.entity.Account;
import com.commonsso.platform.model.entity.AccountCredential;

import java.time.Instant;
import java.util.UUID;

public interface AccountCredentialService {

    AccountCredential createCredential(Account account, String rawPassword);

    AccountCredential getCredential(UUID accountId);

    boolean matches(UUID accountId, String rawPassword);

    AccountCredential changePassword(UUID accountId, String newPassword);

    AccountCredential recordFailedAttempt(UUID accountId);

    AccountCredential resetFailedAttempts(UUID accountId);

    AccountCredential lockUntil(UUID accountId, Instant lockedUntil);
}