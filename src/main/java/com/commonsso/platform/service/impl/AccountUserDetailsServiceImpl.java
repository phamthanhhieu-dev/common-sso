package com.commonsso.platform.service.impl;

import com.commonsso.platform.common.constant.Const;
import com.commonsso.platform.model.entity.Account;
import com.commonsso.platform.model.entity.AccountCredential;
import com.commonsso.platform.repository.AccountCredentialRepository;
import com.commonsso.platform.repository.AccountRepository;
import com.commonsso.platform.repository.PrincipalRoleRepository;
import com.commonsso.platform.service.AccountUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountUserDetailsServiceImpl implements AccountUserDetailsService {

    private final AccountRepository accountRepository;
    private final AccountCredentialRepository accountCredentialRepository;
    private final PrincipalRoleRepository principalRoleRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid username or password"));

        AccountCredential credential = accountCredentialRepository.findByAccountId(account.getId())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid username or password"));

        String accountStatus = account.getStatus();
        String principalStatus = account.getPrincipal().getStatus();

        boolean locked = Const.Status.LOCKED.equals(accountStatus)
                || Const.Status.LOCKED.equals(principalStatus)
                || (credential.getLockedUntil() != null
                && credential.getLockedUntil().isAfter(Instant.now()));

        boolean disabled = (!Const.Status.ACTIVE.equals(accountStatus)
                && !Const.Status.LOCKED.equals(accountStatus))
                || (!Const.Status.ACTIVE.equals(principalStatus)
                && !Const.Status.LOCKED.equals(principalStatus));

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(Const.Common.ROLE_USER));

        principalRoleRepository.findPermissionCodesByPrincipalId(account.getPrincipal().getId())
                .stream()
                .map(SimpleGrantedAuthority::new)
                .forEach(authorities::add);

        return User.withUsername(account.getUsername())
                .password(credential.getPasswordHash())
                .authorities(authorities)
                .accountLocked(locked)
                .disabled(disabled)
                .build();
    }
}
