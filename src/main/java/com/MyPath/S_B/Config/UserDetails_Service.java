package com.MyPath.S_B.Config;

import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetails_Service implements UserDetailsService {
    @Autowired
    private Account_Repo account_repo;

    @Override
    public UserDetails loadUserByUsername(String numGmail) throws UsernameNotFoundException {
        System.out.println("Loading user by UserDetails: " + numGmail);
        Account c = account_repo.findOneByNumGmail(numGmail);
        if (c == null) {
            throw new UsernameNotFoundException("User not found with numGmail: " + numGmail);
        }
        return User.builder()
                .username(c.getNumGmail())
                .password(c.getPassword())
                .roles(String.valueOf(c.getRole()))
                .disabled(!c.isVerified())
                .build();
    }
}
