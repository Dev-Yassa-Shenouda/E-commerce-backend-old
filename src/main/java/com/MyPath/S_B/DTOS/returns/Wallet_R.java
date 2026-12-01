package com.MyPath.S_B.DTOS.returns;

import java.util.UUID;

public record Wallet_R(
        UUID id,
        UUID accountId,
        String accountNumGmail,
        double balance,
        String currency
) {}
