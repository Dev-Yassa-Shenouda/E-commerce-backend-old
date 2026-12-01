package com.MyPath.S_B.DTOS.returns;

import java.util.UUID;

public record Category_WithoutProducts(
        UUID id,
        String name,
        String description
) {}
