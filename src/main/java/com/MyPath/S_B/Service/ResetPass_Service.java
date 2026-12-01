//package com.MyPath.S_B.Service;
//
//import com.MyPath.S_B.DTOS.ResetPass_Create;
//import com.MyPath.S_B.DTOS.returns.Account_R;
//import com.MyPath.S_B.DataBase.Account_Repo;
//import com.MyPath.S_B.DataBase.ForgetPass_Repo;
//import com.MyPath.S_B.Entity.Account.Account;
//import com.MyPath.S_B.Entity.Account.ForgetPass;
//import com.MyPath.S_B.Exceptions.throwException;
//import com.MyPath.S_B.Sms.SendingGmail;
//import com.MyPath.S_B.Sms.SmsService;
//import jakarta.transaction.Transactional;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//
//@Service
//public class ResetPass_Service {
//    @Autowired
//    private SendingGmail sindingGmail;
//    @Autowired
//    private Account_Repo account_Repo;
//    @Autowired
//    private ForgetPass_Repo forgetPass_Repo;
//    @Autowired
//    private SmsService smsService;
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//
//    @Transactional
//    public void forgetpassGmail(String gmail) {
//        Account c = account_Repo.findOneByNumGmail(gmail);
//        if (c == null) {
//            throw throwException.Global("Account with this gmail not found", 404);
//        }
//        ForgetPass forgetpass = new ForgetPass();
//        String code = sindingGmail.random();
//        forgetpass.setCode(code);
//        forgetpass.setNumGmail(gmail);
//        forgetPass_Repo.save(forgetpass);
//        System.out.println("To reset pass please enter code: " + code);
//        sindingGmail.sendResetPassToGmail(gmail, "To reset pass please enter code: " + code);
//    }
//
//    @Transactional
//    public void forgetpassPhone(String phone) {
//        Account c = account_Repo.findOneByNumGmail(phone);
//        if (c == null) {
//            throw throwException.Global("Account with this gmail not found", 404);
//        }
//
//        ForgetPass forgetpass = new ForgetPass();
//        String code = sindingGmail.random();
//        forgetpass.setCode(code);
//        forgetpass.setNumGmail(phone);
//        forgetPass_Repo.save(forgetpass);
//        smsService.sendSms(phone, "To reset pass please enter code: " + code);
//    }
//
//    @Transactional
//    @PreAuthorize("@securityUtils.isOwnerByNumGmail(#resetPass_Create.numGmail())")
//    public Account_R ResetPassNumGmail(ResetPass_Create resetPass_Create) {
//        Account c = account_Repo.findOneByNumGmail(resetPass_Create.numGmail());
//        if (c == null) {
//            throw throwException.Global("Account with this gmail not found", 404);
//        }
//        ForgetPass forgetPass = forgetPass_Repo.findOneByNumGmail(resetPass_Create.numGmail());
//        if (forgetPass == null) {
//            throw throwException.Global("Please request a password reset first", 400);
//        }
//        if (forgetPass.getExpiryDate().isBefore(LocalDateTime.now())) {
//            throw throwException.Global("Code has expired, please request a new password reset", 400);
//        }
//        if (!forgetPass.getCode().equals(resetPass_Create.code())) {
//            throw throwException.Global("Invalid code", 400);
//        }
//        if (passwordEncoder.matches((resetPass_Create.newPassword()), c.getPassword())) {
//            throw throwException.Global("New password cannot be the same as the old password", 400);
//        }
//        c.setPassword(passwordEncoder.encode(resetPass_Create.newPassword()));
//        forgetPass_Repo.delete(forgetPass);
//        return toAccount_R(account_Repo.save(c));
//    }
//
//
//    private Account_R toAccount_R(Account account) {
//        return new Account_R(
//                account.getId(),
//                account.getUsername(),
//                account.getNumGmail(),
//                account.getRole(),
//                account.getWallet().getId(),
//                account.getCart().getId(),
//                account.getRegistrationDate()
//        );
//    }
//
//
//}
