package com.MyPath.S_B.DTOS;

import jakarta.validation.constraints.NotBlank;

public record Login_Create(
        @NotBlank(message = "Email is required")
        String NumGmail,

        @NotBlank(message = "Password is required")
        String password

) {
}
