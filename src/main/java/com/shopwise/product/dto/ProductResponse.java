package com.shopwise.product.dto;
import com.shopwise.product.domain.Product;
import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String category,
        String description,
        BigDecimal price,
        BigDecimal rating,
        String badge,
        String imageUrl,
        boolean active
) {
 public static ProductResponse from(Product product) {
  return new ProductResponse(
          product.getId(),
          product.getSku(),
          product.getName(),
          product.getCategory(),
          product.getDescription(),
          product.getPrice(),
          product.getRating(),
          product.getBadge(),
          product.getImageUrl(),
          product.isActive()
  );
 }
}
