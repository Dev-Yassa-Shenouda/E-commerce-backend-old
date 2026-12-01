package com.MyPath.S_B.DTOS.returns;

import lombok.Data;

import java.util.UUID;

@Data
public class PlaceOrderDto {
    UUID accountId;
    String address;
    String description;
}
