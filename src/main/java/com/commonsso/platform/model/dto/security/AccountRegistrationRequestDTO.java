package com.commonsso.platform.model.dto.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AccountRegistrationRequestDTO {

    @NotBlank(message = "account.registration.username.required")
    @Size(max = 100, message = "account.registration.username.length.invalid")
    private String username;

    @NotBlank(message = "account.registration.email.required")
    @Email(message = "account.email.invalid")
    @Size(max = 255, message = "account.registration.email.length.invalid")
    private String email;

    @Size(max = 150, message = "account.registration.display.name.length.invalid")
    private String displayName;

    @NotBlank(message = "account.registration.password.required")
    private String password;
}
