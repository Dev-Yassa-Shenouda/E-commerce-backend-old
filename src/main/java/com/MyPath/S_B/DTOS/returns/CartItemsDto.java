package com.MyPath.S_B.DTOS.returns;

import lombok.Data;

import java.util.UUID;
@Data
public class CartItemsDto {
    private UUID id;
    private Long price;
    private Long quantity;
    private UUID productId;
    private Long orderId;
    private String productName;
    private byte[] returnedImg;
    private UUID accountId;
}