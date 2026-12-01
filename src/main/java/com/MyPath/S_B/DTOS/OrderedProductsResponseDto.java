package com.MyPath.S_B.DTOS;

import com.MyPath.S_B.DTOS.returns.ProductDto;
import lombok.Data;

import java.util.List;

@Data
public class OrderedProductsResponseDto {
    private List<ProductDto> productsDtoList;
    private Long orderAmount;
}