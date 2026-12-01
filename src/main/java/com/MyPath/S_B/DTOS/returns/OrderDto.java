package com.MyPath.S_B.DTOS.returns;

import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Entity.Enum.PaidOrNo;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderDto {
    private UUID id;

    private String description;

    private String userName;

    private LocalDateTime date = LocalDateTime.now();

    private Long amount;

    private String address;

    private OrderStatus orderStatus; // Delevered, Pending, Canceled

    private PaidOrNo payment;

    private Long totalAmount;

    private Long discount;

    private UUID trackingId;

    private String accountName;

    private String couponName;

    private List<CartItemsDto> CartItems;

}