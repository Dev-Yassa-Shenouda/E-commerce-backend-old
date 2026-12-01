package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Account.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface Wallet_Repo extends JpaRepository<Wallet, UUID> {
}
