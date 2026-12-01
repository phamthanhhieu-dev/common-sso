package com.commonsso.platform.service.impl;

import com.commonsso.platform.common.constant.Const;
import com.commonsso.platform.common.exception.LogicException;
import com.commonsso.platform.model.dto.security.AccountDTO;
import com.commonsso.platform.model.dto.security.AccountRegistrationRequestDTO;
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
    public AccountDTO register(AccountRegistrationRequestDTO accountRegistrationRequestDTO) {
        String username = accountRegistrationRequestDTO.getUsername();
        String email = accountRegistrationRequestDTO.getEmail();
        String rawPassword = accountRegistrationRequestDTO.getPassword();
        String displayName = accountRegistrationRequestDTO.getDisplayName();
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

        return toDTO(account);
    }

    public AccountDTO getAccount(UUID id) {
        return toDTO(loadAccount(id));
    }

    public AccountDTO getByUsername(String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new LogicException("GBUNA_00001", "account.not.found"));
        return toDTO(account);
    }

    @Transactional
    public AccountDTO verifyEmail(UUID accountId) {
        Account account = loadAccount(accountId);
        account.setEmailVerified(true);
        account.setStatus(Const.Status.ACTIVE);

        return toDTO(accountRepository.save(account));
    }

    @Transactional
    public AccountDTO updateStatus(UUID accountId, String status) {
        if (!Const.Status.ACTIVE.equals(status) && !Const.Status.DISABLED.equals(status) && !Const.Status.LOCKED.equals(status)) {
            throw new LogicException("USA_00001", "account.status.invalid");
        }

        Account account = loadAccount(accountId);
        account.setStatus(status);

        principalService.updateStatus(account.getPrincipal().getId(), status);

        return toDTO(accountRepository.save(account));
    }

    private AccountDTO toDTO(Account account) {
        return new AccountDTO(account.getId(), account.getUsername(), account.getEmail(), account.getDisplayName(), account.getStatus(), account.isEmailVerified());
    }

    private Account loadAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new LogicException("GAA_00001", "account.not.found"));
    }
}
