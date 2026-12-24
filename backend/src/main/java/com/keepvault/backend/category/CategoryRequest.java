package com.keepvault.backend.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest (
        @NotBlank(message = "Category name is required")
        @Size(max=100, message = "Maximum 100 characters allowed")
        String name
){}
