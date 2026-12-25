package com.messmate;

import jakarta.validation.constraints.NotBlank;

// The JSON the login page sends
public record LoginRequest(

        @NotBlank(message = "Email is required")
        String email,

        @NotBlank(message = "Password is required")
        String password
) { }
