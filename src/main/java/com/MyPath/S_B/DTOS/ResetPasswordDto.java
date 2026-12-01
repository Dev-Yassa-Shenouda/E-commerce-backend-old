package com.MyPath.S_B.DTOS;

public record ResetPasswordDto(
        String email,
        String code,
        String newPassword
) {
}
