package com.keepvault.backend.item;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ItemSubmitRecord (
        UUID categoryId,
        String name,
        String retailer,
        BigDecimal purchasePrice,
        LocalDate purchaseDate,
        String notes
) {}


