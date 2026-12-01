package com.MyPath.S_B.DTOS;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CouponDto {
    UUID id;

    String name;

    String code;

    Long discountValue;

    LocalDateTime expiryDate;
}
//    public CouponDto(
//            UUID account,
//            DiscountType discountType,
//            double discountValue,
//            LocalDateTime expiryDate,
//            int usageLimit,
//            double minOrderValue
//    ) {
//
//        this(account, "empty", discountType, discountValue, expiryDate, usageLimit, minOrderValue);
//    }
