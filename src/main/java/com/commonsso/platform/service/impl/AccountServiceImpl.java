package com.commonsso.platform.service.impl;

import com.commonsso.platform.common.constant.Const;
import com.commonsso.platform.common.exception.LogicException;
import com.commonsso.platform.model.entity.Account;
import com.commonsso.platform.model.entity.Principal;
import com.commonsso.platform.repository.AccountRepository;
import com.commonsso.platform.service.AccountService;
import com.commonsso.platform.service.PrincipalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final PrincipalService principalService;
    private final AccountCredentialServiceImpl accountCredentialServiceImpl;

    @Transactional
    public Account register(String username, String email, String displayName, String rawPassword) {
        if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || rawPassword == null || rawPassword.isBlank()) {
            throw new LogicException("RA_00001", "account.data.invalid");
        }

        username = username.trim();
        email = email.trim().toLowerCase();

        if (!email.contains("@")) {
            throw new LogicException("RA_00002", "account.email.invalid");
        }

        if (accountRepository.existsByUsername(username)) {
            throw new LogicException("RA_00003", "account.username.exists");
        }

        if (accountRepository.existsByEmail(email)) {
            throw new LogicException("RA_00004", "account.email.exists");
        }

        Principal principal = principalService.createPrincipal(Const.Common.USER);

        Account account = new Account();
        account.setPrincipal(principal);
        account.setUsername(username);
        account.setEmail(email);
        account.setDisplayName(displayName);
        account.setEmailVerified(false);
        account.setStatus(Const.Status.PENDING_VERIFICATION);

        account = accountRepository.save(account);
        accountCredentialServiceImpl.createCredential(account, rawPassword);

        return account;
    }

    public Account getAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new LogicException("GAA_00001", "account.not.found"));
    }

    public Account getByUsername(String username) {
        return accountRepository.findByUsername(username)
                .orElseThrow(() -> new LogicException("GBUNA_00001", "account.not.found"));
    }

    @Transactional
    public Account verifyEmail(UUID accountId) {
        Account account = getAccount(accountId);
        account.setEmailVerified(true);
        account.setStatus(Const.Status.ACTIVE);

        return accountRepository.save(account);
    }

    @Transactional
    public Account updateStatus(UUID accountId, String status) {
        if (!Const.Status.ACTIVE.equals(status) && !Const.Status.DISABLED.equals(status) && !Const.Status.LOCKED.equals(status)) {
            throw new LogicException("USA_00001", "account.status.invalid");
        }

        Account account = getAccount(accountId);
        account.setStatus(status);

        principalService.updateStatus(account.getPrincipal().getId(), status);

        return accountRepository.save(account);
    }
}