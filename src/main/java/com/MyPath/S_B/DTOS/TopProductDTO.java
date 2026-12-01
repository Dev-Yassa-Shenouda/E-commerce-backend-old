package com.MyPath.S_B.DTOS;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class TopProductDTO {

    private UUID id;

    private String name;

    private Long totalSold;

    private Long revenue;
}