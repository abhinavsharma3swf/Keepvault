package com.keepvault.backend.item;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ItemReceiveRecord(
        UUID id,
        UUID categoryId,
        String name,
        String retailer,
        BigDecimal purchasePrice,
        LocalDate purchaseDate,
        String notes,
        OffsetDateTime createdAt
){}
