package com.MyPath.S_B.Service;

import com.MyPath.S_B.DTOS.PAID.Wallet_Create;
import com.MyPath.S_B.DTOS.returns.Wallet_R;
import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.DataBase.Wallet_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Account.Wallet;
import com.MyPath.S_B.Entity.Enum.WalletType;
import com.MyPath.S_B.Exceptions.throwException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class Wallet_Service {
    @Autowired
    private Wallet_Repo wallet_Repo;

    @Autowired
    private Account_Repo account_Repo;

    @PreAuthorize("@securityAuth.isAdmin()")
    public Wallet_R findOne(UUID Id) {
        return wallet_Repo.findById(Id).map(this::toWallet_R).orElseThrow(() -> throwException.Global("Wallet not found", 404));
    }

    @PreAuthorize("@securityAuth.isOwner_Admin(#accountId)")
    public Wallet_R findOneByAccountId(UUID accountId) {
        Account account = account_Repo.findById(accountId).orElseThrow(() -> throwException.Global("Account not found", 404));
        return toWallet_R(account.getWallet());
    }

    @Transactional
    public Wallet transaction(Wallet_Create walletCreate) {
        System.out.println("balance before transaction: ");
        Wallet wallet =account_Repo.findById(walletCreate.accountId()).orElseThrow(() -> throwException.Global("Wallet not found", 404)).getWallet();
        if (walletCreate.status().equals(WalletType.DEPOSIT)) {
            wallet.setBalance(wallet.getBalance() + walletCreate.amount());
        } else if (walletCreate.status().equals(WalletType.WITHDRAW)) {
            if (wallet.getBalance() < walletCreate.amount()) {
                throw throwException.Global("Insufficient balance", 400);
            }
            wallet.setBalance(wallet.getBalance() - walletCreate.amount());
            System.out.println("balance after withdraw: " + wallet.getBalance());
        }
        return wallet_Repo.save(wallet);
    }
    @Transactional
    public Wallet_R transactionWallet(Wallet_Create walletCreate) {
        return toWallet_R(transaction(walletCreate));
    }
//    @Transactional
//    @PreAuthorize("@securityAuth.isOwner_Admin(#Id)")
//    public Wallet_R Withdraw(UUID accountId, double amount) {
//        Account a = account_Repo.findById(accountId).orElseThrow(() -> throwException.Global("Account not found", 404));
//        if (a.getWallet().getBalance() < amount) {
//            throw throwException.Global("Insufficient balance", 400);
//        }
//        a.getWallet().setBalance(a.getWallet().getBalance() - amount);
//        return toWallet_R(account_Repo.save(a).getWallet());
//    }


    private Wallet_R toWallet_R(Wallet wallet) {
        return new Wallet_R(
                wallet.getId(),
                wallet.getAccount().getId(),
                wallet.getAccount().getNumGmail(),
                wallet.getBalance(),
                wallet.getCurrency()
        );
    }

    @PreAuthorize("@securityAuth.isAdmin()")
    public List<Wallet_R> findAllWallets() {
        return wallet_Repo.findAll().stream()
                .map(this::toWallet_R)
                .toList();
    }

}
