package com.MyPath.S_B.DTOS;

import lombok.Data;
import java.util.UUID;

@Data
public class FaqDto {
    private UUID id;
    private String question;
    private String answer;
    private UUID productId;

}