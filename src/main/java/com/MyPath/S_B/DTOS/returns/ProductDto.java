package com.MyPath.S_B.DTOS.returns;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@RequiredArgsConstructor
public class ProductDto {
    UUID id;
    String name;
    String description;
    Long price;
    int stock;
    LocalDateTime createdAt;
    String category;
    byte[] img;
    Long quantity;
}
