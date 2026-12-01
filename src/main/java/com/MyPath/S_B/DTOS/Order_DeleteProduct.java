package com.MyPath.S_B.DTOS;

import java.util.UUID;

public record Order_DeleteProduct(
        UUID accountId,
        UUID productId,
        UUID orderId
) {
}
