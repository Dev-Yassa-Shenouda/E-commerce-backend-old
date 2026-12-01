//package com.MyPath.S_B.Service;
//
//import com.MyPath.S_B.DTOS.SignUpNumGmail_1;
//import com.MyPath.S_B.DTOS.SignUpNumGmail_2;
//import com.MyPath.S_B.DTOS.returns.Account_R;
//import com.MyPath.S_B.DataBase.Account_Repo;
//import com.MyPath.S_B.DataBase.ConfirmAccount_Repo;
//import com.MyPath.S_B.DataBase.Wallet_Repo;
//import com.MyPath.S_B.Entity.Account.Account;
//import com.MyPath.S_B.Entity.Account.ConfirmAccount;
//import com.MyPath.S_B.Entity.Account.Wallet;
//import com.MyPath.S_B.Entity.Cart.Cart;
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
//import java.util.Objects;
//
//@Service
//public class SignUp_Service {
//    @Autowired
//    private Account_Repo account_repo;
//    @Autowired
//    private ConfirmAccount_Repo confirm_repo;
//    @Autowired
//    private SendingGmail sendingGmail;
//    @Autowired
//    private SmsService smsService;
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//    @Autowired
//    private Wallet_Repo wallet_Repo;
//
//
//    @PreAuthorize("@securityAuth.isOwner(#Id)")
//    public Account_R deleteOne(UUID Id) {
//        Account c = account_repo.findById(Id).orElseThrow(() -> throwException.Global("Account not found", 404));
//        account_repo.delete(c);
//        return toAccount_R(c);
//    }
//
//
//    @Transactional
//    public void SignUpNum_1(SignUpNumGmail_1 signUP1) {
//        find(signUP1.NumGmail());
//        String code = smsService.random();
//        ConfirmAccount confirmAccount = new ConfirmAccount();
//        confirmAccount.setCode(code);
//        confirmAccount.setUserName(signUP1.userName());
//        confirmAccount.setNumGmail(signUP1.NumGmail());
//        confirmAccount.setPassword(passwordEncoder.encode(signUP1.password()));
//        confirm_repo.save(confirmAccount);
//        smsService.sendSms(signUP1.NumGmail(), "To confirm your account, please use the following code: " + code);
//    }
//
//
//
//
//}
