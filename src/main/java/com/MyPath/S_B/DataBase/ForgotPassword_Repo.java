package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Account.ForgotPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ForgotPassword_Repo extends JpaRepository<ForgotPassword, UUID> {
    ForgotPassword findOneByEmail(String email);

    void deleteByEmail(String email);
}

