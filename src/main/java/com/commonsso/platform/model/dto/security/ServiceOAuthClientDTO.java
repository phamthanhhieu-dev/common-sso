package com.commonsso.platform.model.dto.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceOAuthClientDTO {

    private String clientId;
    private String clientSecret;
}