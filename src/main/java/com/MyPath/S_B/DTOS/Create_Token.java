package com.MyPath.S_B.DTOS;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record Create_Token(
        @NotBlank(message = "UserName is a field required")
        String NumGmail,
        @NotBlank(message = "Password is a field required")
        @Size(min = 6, max = 15, message = "Password must be exactly 6 characters long")
        String password
) {
}
