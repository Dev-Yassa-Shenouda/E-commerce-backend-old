package com.MyPath.S_B.Service;

import com.MyPath.S_B.Config.JwtHelper;
import com.MyPath.S_B.DTOS.Create_Token;
import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Exceptions.throwException;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class CreateTokenForLogin{
    @Autowired
    private Account_Repo account_repo;
    @Autowired
    private AuthenticationManager auth;
    @Autowired
    private JwtHelper jwtHelper;

    public String createToken(Create_Token create_token) {
        Account c = account_repo.findOneByNumGmail(create_token.NumGmail());
        if (c == null) {
            throw throwException.Global("Account not found", 404);
        }

        var v = new UsernamePasswordAuthenticationToken(create_token.NumGmail(), create_token.password());
        auth.authenticate(v);

        Map<String, Object> Claims = new HashMap<>();
        Claims.put("Account_Id", c.getId());

        UserDetails user = User.builder()
                .username(c.getNumGmail())
                .password(c.getPassword())
                .roles(String.valueOf(c.getRole()))
                .build();

        return jwtHelper.CreateToken(Claims, user);
    }
}

