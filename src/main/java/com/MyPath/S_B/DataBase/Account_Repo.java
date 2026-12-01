package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Enum.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface Account_Repo extends JpaRepository<Account, UUID> {
    Account findOneByUserName(String username);

    Account findOneByNumGmail(String s);

    long countByRole(Role role);

    Account findByRole(Role role);

    boolean existsByUserName(String name);
}
