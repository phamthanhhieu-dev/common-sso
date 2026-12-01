package com.commonsso.platform.service;

import org.springframework.security.core.userdetails.UserDetails;

public interface AccountUserDetailsService {
    UserDetails loadUserByUsername(String username);
}
