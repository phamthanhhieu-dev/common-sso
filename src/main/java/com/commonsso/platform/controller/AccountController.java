package com.commonsso.platform.controller;

import com.commonsso.platform.common.constant.Const;
import com.commonsso.platform.model.dto.security.AccountDTO;
import com.commonsso.platform.model.dto.security.AccountRegistrationRequestDTO;
import com.commonsso.platform.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Const.Path.API + Const.Version.V1 + Const.Domain.ACCOUNT)
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping(Const.Path.REGISTER)
    public ResponseEntity<?> register(@Valid @RequestBody AccountRegistrationRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.register(request));
    }
}
