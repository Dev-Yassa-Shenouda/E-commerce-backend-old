package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Account.ConfirmAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ConfirmAccount_Repo extends JpaRepository<ConfirmAccount, UUID> {
    ConfirmAccount findOneByEmail(String s);

    void deleteAllByEmail(String email);
}
