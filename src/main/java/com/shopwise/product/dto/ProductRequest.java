
package com.shopwise.product.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(message = "SKU is required")
        @Size(max = 50, message = "SKU cannot exceed 50 characters")
        String sku,

        @NotBlank(message = "Product name is required")
        @Size(max = 200, message = "Product name cannot exceed 200 characters")
        String name,

        @NotBlank(message = "Category is required")
        @Size(max = 80, message = "Category cannot exceed 80 characters")
        String category,

        @Size(max = 1000, message = "Description cannot exceed 1000 characters")
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        @Digits(integer = 10, fraction = 2,
                message = "Price must have at most 10 integer digits and 2 decimal places")
        BigDecimal price,

        @DecimalMin(value = "0.0", message = "Rating cannot be less than zero")
        @DecimalMax(value = "5.0", message = "Rating cannot exceed 5")
        @Digits(integer = 1, fraction = 1,
                message = "Rating must have at most 1 integer digit and 1 decimal place")
        BigDecimal rating,

        @Size(max = 40, message = "Badge cannot exceed 40 characters")
        String badge,

        @Pattern(
                regexp = "^(https?://.*)?$",
                message = "Image URL must start with http:// or https://"
        )
        @Size(max = 1000, message = "Image URL cannot exceed 1000 characters")
        String imageUrl,

        // Mandatory: true or false
        @NotNull(message = "Active status must be provided")
        Boolean active

) {}
