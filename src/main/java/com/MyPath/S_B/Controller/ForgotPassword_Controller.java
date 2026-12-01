package com.MyPath.S_B.Controller;

import com.MyPath.S_B.DTOS.ResetPasswordDto;
import com.MyPath.S_B.DTOS.VerifyEmailDto;
import com.MyPath.S_B.Service.ForgotPassword_Service;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/forgot-password")
@RequiredArgsConstructor
public class ForgotPassword_Controller {
    @Autowired
    private final ForgotPassword_Service forgotPassword_Service;

    @PostMapping()
    public ResponseEntity<?> sendCode(@RequestParam String email) {
        try {
            forgotPassword_Service.sendCode(email);
            System.out.println("Verification code sent to email: " + email);
            return ResponseEntity.ok("Verification code sent to email.");
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }


    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestBody VerifyEmailDto verifyEmailDto) {
            System.out.println(" Received email: " + verifyEmailDto.email());
            System.out.println(" Received code: " + verifyEmailDto.code());
        try {
            forgotPassword_Service.verifyOtp(verifyEmailDto.email(), verifyEmailDto.code());
            return ResponseEntity.ok("Email verified successfully.");
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordDto dto) {
        System.out.println("Received reset password request for email: " + dto);
        try {
            forgotPassword_Service.resetPassword(dto);
            return ResponseEntity.ok("Password changed successfully.");
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
