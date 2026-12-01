package com.MyPath.S_B.DTOS;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Data
public class ReviewDto {
    private UUID id;
    private Long rating;
    private String description;
    private MultipartFile img;
    private byte[] returnedImg;
    private UUID accountId;
    private UUID productId;
    private String Username;
}

