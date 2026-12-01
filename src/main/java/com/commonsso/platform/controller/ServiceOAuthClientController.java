package com.commonsso.platform.controller;

import com.commonsso.platform.common.annotation.CheckPermission;
import com.commonsso.platform.common.constant.Const;
import com.commonsso.platform.common.constant.Permission;
import com.commonsso.platform.model.dto.security.ServiceOAuthClientDTO;
import com.commonsso.platform.service.ServiceOAuthClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Const.Path.API + Const.Version.V1 + Const.Domain.SERVICE_OAUTH_CLIENT)
@RequiredArgsConstructor
public class ServiceOAuthClientController {

    private final ServiceOAuthClientService serviceOAuthClientService;

    @PostMapping("/{serviceCode}")
    @CheckPermission(Permission.CLIENT_CREATE)
    public ResponseEntity<ServiceOAuthClientDTO> createClient(@PathVariable String serviceCode) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(serviceOAuthClientService.createClient(serviceCode));
    }
}