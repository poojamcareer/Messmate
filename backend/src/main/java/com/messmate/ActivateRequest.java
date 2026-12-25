package com.messmate;

import jakarta.validation.constraints.NotBlank;

// The JSON a student sends the first time, to choose their own password
public record ActivateRequest(

        @NotBlank(message = "Email is required")
        String email,

        @NotBlank(message = "Activation code is required")
        String code,

        @NotBlank(message = "Password is required")
        String password
) { }
