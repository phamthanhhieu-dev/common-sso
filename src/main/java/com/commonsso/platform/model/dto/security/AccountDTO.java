package com.commonsso.platform.model.dto.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountDTO {

    private UUID id;
    private String username;
    private String email;
    private String displayName;
    private String status;
    private boolean emailVerified;
}
