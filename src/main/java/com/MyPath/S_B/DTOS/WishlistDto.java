package com.MyPath.S_B.DTOS;

import lombok.Data;

import java.util.UUID;

@Data
public class WishlistDto {
    UUID accountId;
    UUID productId;
    UUID id;
    String productName;
    String productDescription;
    byte[] img;
    Long price;
}