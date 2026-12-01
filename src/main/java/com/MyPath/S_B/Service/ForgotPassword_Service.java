package com.MyPath.S_B.Service;

import com.MyPath.S_B.DTOS.ResetPasswordDto;
import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.DataBase.ForgotPassword_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Account.ForgotPassword;
import com.MyPath.S_B.Sms.MailSenderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ForgotPassword_Service {
    private final Account_Repo accountRepo;
    private final ForgotPassword_Repo forgotPassword_repo;
    private final MailSenderService mailSender;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom random = new SecureRandom();

    @Transactional
    public void sendCode(String email) {
         Account account = accountRepo.findOneByNumGmail(email);
        if (account == null) {
            throw new IllegalArgumentException("No account found with the provided email.");
        }

        ForgotPassword previous = forgotPassword_repo.findOneByEmail(email);
        if (previous != null) {
//            if (previous.getExpiryDate().isAfter(LocalDateTime.now())) {
//                throw new IllegalStateException("Please wait before requesting another code.");
//            }
            forgotPassword_repo.delete(previous);
            forgotPassword_repo.flush();
        }
        String code = mailSender.random();
        ForgotPassword forgotPassword = new ForgotPassword();
        forgotPassword.setCode(code);
        forgotPassword.setEmail(email);
        forgotPassword_repo.save(forgotPassword);
        mailSender.send(email, code);
    }


    public void verifyOtp(String email, String otp) {
         getValidOtp(email, otp);
    }

    @Transactional
    public void resetPassword(ResetPasswordDto resetPasswordDto) {
        if (resetPasswordDto.newPassword() == null || resetPasswordDto.newPassword().length() < 8 || resetPasswordDto.newPassword().length() > 72) {
            throw new IllegalArgumentException("Password must be between 8 and 72 characters.");
        }

        ForgotPassword resetOtp = getValidOtp(resetPasswordDto.email(), resetPasswordDto.code());
        Account account = accountRepo.findOneByNumGmail(resetPasswordDto.email());
        if (account == null) {
            throw new IllegalArgumentException("Invalid request.");
        }
        account.setPassword(passwordEncoder.encode(resetPasswordDto.newPassword()));
        accountRepo.save(account);
        forgotPassword_repo.delete(resetOtp);
    }


    private ForgotPassword getValidOtp(String email, String code) {

        ForgotPassword forgotPassword = forgotPassword_repo.findOneByEmail(email);
        if (forgotPassword == null) throw new IllegalArgumentException("Invalid or expired code.");

        if (forgotPassword.getExpiryDate().isBefore(LocalDateTime.now())) {
            forgotPassword_repo.delete(forgotPassword);
            throw new IllegalArgumentException("Invalid or444 expired code.");
        }


        if (forgotPassword.getAttempts() >= 5) {
            forgotPassword_repo.delete(forgotPassword);
            throw new IllegalArgumentException("Too many attempts. Request a new code.");
        }

        if (code == null || !code.matches("\\d{6}") || !code.equals(forgotPassword.getCode())) {
            forgotPassword.setAttempts(forgotPassword.getAttempts() + 1);
            forgotPassword_repo.save(forgotPassword);
            throw new IllegalArgumentException("Invalid or e555xpired code.");
        }
        return forgotPassword;
    }
}
