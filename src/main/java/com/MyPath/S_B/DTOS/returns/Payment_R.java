package com.MyPath.S_B.DTOS.returns;

import com.MyPath.S_B.Entity.Enum.PaidOrNo;
import com.MyPath.S_B.Entity.Enum.PaymentMethod;

import java.time.LocalDateTime;
import java.util.UUID;

public record Payment_R(
        UUID id,
        UUID accountId,
        String accountName,
        UUID orderId,
        double amount,
        PaymentMethod method,
        PaidOrNo paidOrNo,
        LocalDateTime paymentDate
) {}
