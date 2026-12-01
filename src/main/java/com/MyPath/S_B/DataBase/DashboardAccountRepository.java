package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Enum.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DashboardAccountRepository
        extends JpaRepository<Account, UUID> {


}