package com.MyPath.S_B.DTOS;

import com.MyPath.S_B.DTOS.returns.ProductDto;
import lombok.Data;

import java.util.List;

@Data
public class ProductDetailsDto {
    private ProductDto productDto;
    private List<ReviewDto> reviewDtoList;
    private List<FaqDto> faqDtoList;

}
