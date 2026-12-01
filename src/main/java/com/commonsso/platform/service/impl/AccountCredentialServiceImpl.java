package com.commonsso.platform.service.impl;

import com.commonsso.platform.common.exception.LogicException;
import com.commonsso.platform.model.entity.Account;
import com.commonsso.platform.model.entity.AccountCredential;
import com.commonsso.platform.repository.AccountCredentialRepository;
import com.commonsso.platform.service.AccountCredentialService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountCredentialServiceImpl implements AccountCredentialService {

    private final AccountCredentialRepository accountCredentialRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AccountCredential createCredential(Account account, String rawPassword) {
        if (account == null || rawPassword == null || rawPassword.isBlank()) {
            throw new LogicException("CCAC_00001", "credential.data.invalid");
        }

        if (accountCredentialRepository.existsByAccountId(account.getId())) {
            throw new LogicException("CCAC_00002", "credential.already.exists");
        }

        AccountCredential credential = new AccountCredential();
        credential.setAccount(account);
        credential.setPasswordHash(passwordEncoder.encode(rawPassword));
        credential.setPasswordChangedAt(Instant.now());
        credential.setFailedAttempts(0);

        return accountCredentialRepository.save(credential);
    }

    public AccountCredential getCredential(UUID accountId) {
        return accountCredentialRepository.findByAccountId(accountId)
                .orElseThrow(() -> new LogicException("GCAC_00001", "credential.not.found"));
    }

    public boolean matches(UUID accountId, String rawPassword) {
        if (rawPassword == null) {
            return false;
        }

        AccountCredential credential = getCredential(accountId);

        if (credential.getLockedUntil() != null && credential.getLockedUntil().isAfter(Instant.now())) {
            return false;
        }

        return passwordEncoder.matches(rawPassword, credential.getPasswordHash());
    }

    @Transactional
    public AccountCredential changePassword(UUID accountId, String newPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            throw new LogicException("CPAC_00001", "credential.password.invalid");
        }

        AccountCredential credential = getCredential(accountId);
        credential.setPasswordHash(passwordEncoder.encode(newPassword));
        credential.setPasswordChangedAt(Instant.now());
        credential.setFailedAttempts(0);
        credential.setLockedUntil(null);

        return accountCredentialRepository.save(credential);
    }

    @Transactional
    public AccountCredential recordFailedAttempt(UUID accountId) {
        AccountCredential credential = getCredential(accountId);
        credential.setFailedAttempts(credential.getFailedAttempts() + 1);

        return accountCredentialRepository.save(credential);
    }

    @Transactional
    public AccountCredential resetFailedAttempts(UUID accountId) {
        AccountCredential credential = getCredential(accountId);
        credential.setFailedAttempts(0);
        credential.setLockedUntil(null);

        return accountCredentialRepository.save(credential);
    }

    @Transactional
    public AccountCredential lockUntil(UUID accountId, Instant lockedUntil) {
        if (lockedUntil == null || !lockedUntil.isAfter(Instant.now())) {
            throw new LogicException("LUAC_00001", "credential.lock.time.invalid");
        }

        AccountCredential credential = getCredential(accountId);
        credential.setLockedUntil(lockedUntil);

        return accountCredentialRepository.save(credential);
    }
}