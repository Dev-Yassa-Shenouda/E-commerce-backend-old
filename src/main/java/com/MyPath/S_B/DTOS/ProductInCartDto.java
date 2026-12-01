package com.MyPath.S_B.DTOS;

import java.util.UUID;

public record ProductInCartDto(
        UUID accountId,
        UUID productId
) {
}

