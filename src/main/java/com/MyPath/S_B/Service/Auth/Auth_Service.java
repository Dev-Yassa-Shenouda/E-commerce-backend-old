package com.MyPath.S_B.Service.Auth;

import com.MyPath.S_B.DTOS.VerifyEmailDto;
import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.DataBase.ConfirmAccount_Repo;
import com.MyPath.S_B.DataBase.Order_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Account.ConfirmAccount;
import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Entity.Enum.Role;
import com.MyPath.S_B.Entity.Order.Order;
import com.MyPath.S_B.Sms.MailSenderService;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class Auth_Service {
    @Autowired
    private Account_Repo account_repo;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private Order_Repo order_repo;
    @Autowired
    private ConfirmAccount_Repo confirmAccount_repo;
    @Autowired
    private MailSenderService mailSenderService;

    @Transactional
    public void createUser(SignupRequest signupRequest) {
        Account account = account_repo.findOneByNumGmail(signupRequest.getEmail());
        if (account != null && account.isVerified()) {
            throw new RuntimeException("Email already exists");
        }
        if (account == null) {
            account = new Account();
            account.setNumGmail(signupRequest.getEmail());
        }
        account.setUserName(signupRequest.getName());
        account.setPassword(bCryptPasswordEncoder.encode(signupRequest.getPassword()));
        account.setRole(Role.USER);
        sendMail(account_repo.save(account).getNumGmail());
    }

    @Transactional
    public void sendMail(String email) {
        String code = mailSenderService.random();
        ConfirmAccount confirmAccount = new ConfirmAccount();
        confirmAccount.setCode(code);
        confirmAccount.setEmail(email);
        confirmAccount_repo.save(confirmAccount);
        mailSenderService.send(email, code);
    }


    // Check if the user exists and is verified
    public boolean hasUserWithEmail(String email) {
        Account account = account_repo.findOneByNumGmail(email);
        return account != null && account.isVerified();
    }

    // Check if the user exists and is not verified
    public boolean hasUserWithEmailInWaitingVerify(String email) {
        Account account = account_repo.findOneByNumGmail(email);
        return account != null && !account.isVerified();
    }

    // Check if the user exists and is not verified, and delete the confirmation code if it exists
    @Transactional
    public boolean hasUserWithEmailAndNotVerify(String email) {
        Account account = account_repo.findOneByNumGmail(email);
        if (account != null && !account.isVerified()) {
            confirmAccount_repo.deleteAllByEmail(email);
        }
        return account != null && account.isVerified();
    }

    @PostConstruct
    public void createAdminAccount() {
        Account acc = account_repo.findByRole(Role.ADMIN);
        if (acc == null) {
            acc = new Account();
            acc.setUserName("Admin");
            acc.setNumGmail("admin@gmail.com");
            acc.setPassword(bCryptPasswordEncoder.encode("admin123"));
            acc.setRole(Role.ADMIN);
            acc.setVerified(true);
            account_repo.save(acc);
        }
    }

    @Transactional
    public UserDto verifyEmail(VerifyEmailDto verifyEmailDto) {
        if (!hasUserWithEmailInWaitingVerify(verifyEmailDto.email())) {
            throw new RuntimeException("Invalid email address");
        }
        ConfirmAccount confirmAccount = confirmAccount_repo.findOneByEmail(verifyEmailDto.email());
        if (confirmAccount == null) {
            throw new RuntimeException("No confirmation code found for this email");
        }
        if (!confirmAccount.getCode().equals(verifyEmailDto.code()) || confirmAccount.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Invalid confirmation code");
        }
        Account account = account_repo.findOneByNumGmail(verifyEmailDto.email());
        if (account == null) {
            throw new RuntimeException("Account not found");
        }

        account.setVerified(true);
        account_repo.save(account);
        confirmAccount_repo.delete(confirmAccount);
        Order order = new Order();
        order.setAccount(account);
        order.setAmount(0L);
        order.setDiscount(0L);
        order.setTotalAmount(0L);
        order.setOrderStatus(OrderStatus.PENDING);
        order_repo.save(order);
        UserDto userDto = new UserDto();
        userDto.setId(account.getId());
        userDto.setName(account.getUsername());
        userDto.setEmail(account.getNumGmail());
        userDto.setRole(account.getRole());
        return userDto;
    }

}
