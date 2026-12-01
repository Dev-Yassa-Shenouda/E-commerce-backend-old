package com.MyPath.S_B.Config;

import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Enum.Role;
import com.MyPath.S_B.Exceptions.throwException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;
@Component("securityAuth")
public class SecurityAuth {
    @Autowired
    private Account_Repo account_repo;

    public boolean isOwner(UUID Id) {
        Account acc2 = account_repo.findById(Id).orElseThrow(() -> throwException.Global("Account not found", 404));
        UserDetails n = (UserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Account acc1 = account_repo.findOneByNumGmail(n.getUsername());
        return Objects.equals(acc2.getId(), acc1.getId());
    }

//    public boolean isOwnerByNumGmail(String numGmail) {
//        UserDetails n = (UserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        Account acc2 = account_repo.findOneByNumGmail(numGmail);
//        if (acc2 == null) {
//            throw throwException.Global("Account not found", 404);
//        }
//        Account acc1 = account_repo.findOneByNumGmail(n.getUsername());
//        return Objects.equals(acc2.getNumGmail(), acc1.getNumGmail());
//    }

    public boolean isAdmin() {
        UserDetails n = (UserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        assert n != null;
        Account ac = account_repo.findOneByNumGmail(n.getUsername());
        return ac.getRole().equals(Role.ADMIN);
    }

    public boolean isOwner_Admin(UUID Id) {
        UserDetails n = (UserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        assert n != null;
        Account acc2 = account_repo.findById(Id).orElseThrow(() -> throwException.Global("Account not found", 404));
        Account acc1 = account_repo.findOneByNumGmail(n.getUsername());
        return Objects.equals(acc2.getId(), acc1.getId()) || isAdmin();
    }


}
