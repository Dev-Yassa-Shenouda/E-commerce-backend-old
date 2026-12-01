package com.MyPath.S_B.DTOS;

public record ResetPass_Create(
        String numGmail,
        String newPassword,
        String code
) {
}
