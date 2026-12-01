package com.MyPath.S_B.DTOS.PAID;

import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Enum.WalletType;

import java.util.UUID;

public record Wallet_Create(
        UUID accountId,
        double amount,
        WalletType status
) {
}
