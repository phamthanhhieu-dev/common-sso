package com.commonsso.platform.common.configuration.security;

import com.commonsso.platform.model.entity.Account;
import com.commonsso.platform.model.entity.AccountCredential;
import com.commonsso.platform.repository.AccountRepository;
import com.commonsso.platform.service.impl.AccountCredentialServiceImpl;
import com.commonsso.platform.service.impl.AccountUserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class AccountAuthenticationProvider implements AuthenticationProvider {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MINUTES = 15;

    private final AccountRepository accountRepository;
    private final AccountUserDetailsServiceImpl userDetailsService;
    private final AccountCredentialServiceImpl accountCredentialService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String rawPassword = authentication.getCredentials() == null
                ? null
                : authentication.getCredentials().toString();

        UserDetails userDetails;

        try {
            userDetails = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException exception) {
            throw new BadCredentialsException("Invalid username or password");
        }

        if (!userDetails.isEnabled()) {
            throw new DisabledException("Account is disabled");
        }

        if (!userDetails.isAccountNonLocked()) {
            throw new LockedException("Account is locked");
        }

        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        AccountCredential credential = accountCredentialService.getCredential(account.getId());

        if (rawPassword == null || !passwordEncoder.matches(rawPassword, credential.getPasswordHash())) {
            accountCredentialService.recordFailedAttempt(account.getId());

            credential = accountCredentialService.getCredential(account.getId());

            if (credential.getFailedAttempts() >= MAX_FAILED_ATTEMPTS) {
                accountCredentialService.lockUntil(
                        account.getId(),
                        Instant.now().plusSeconds(LOCK_DURATION_MINUTES * 60)
                );
            }

            throw new BadCredentialsException("Invalid username or password");
        }

        accountCredentialService.resetFailedAttempts(account.getId());

        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
