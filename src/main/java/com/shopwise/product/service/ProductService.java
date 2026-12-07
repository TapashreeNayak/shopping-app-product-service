
package com.shopwise.product.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.shopwise.product.domain.Product;
import com.shopwise.product.dto.ProductRequest;
import com.shopwise.product.dto.ProductResponse;
import com.shopwise.product.exception.DuplicateSkuException;
import com.shopwise.product.exception.ProductNotFoundException;
import com.shopwise.product.repository.ProductRepository;

import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ProductService {

 private final ProductRepository repository;
 private final AuditService auditService;
 private final ObjectMapper objectMapper;

 public ProductService(
         ProductRepository repository,
         AuditService auditService,
         ObjectMapper objectMapper) {

  this.repository = repository;
  this.auditService = auditService;
  this.objectMapper = objectMapper;
 }

 // Fetch active products with optional filtering
 @Transactional(readOnly = true)
 public List<ProductResponse> findProducts(
         String category, String search) {

  return repository.searchActive(
                  normalize(category),
                  normalize(search))
          .stream()
          .map(ProductResponse::from)
          .toList();
 }

 // Fetch product by ID
 @Transactional(readOnly = true)
 public ProductResponse findById(Long id) {

  return ProductResponse.from(
          repository.findById(id)
                  .filter(Product::isActive)
                  .orElseThrow(
                          () -> new ProductNotFoundException(id)
                  )
  );
 }

 // Create product
 public ProductResponse create(ProductRequest r) {

  String sku = r.sku().trim();

  if (repository.existsBySkuIgnoreCase(sku)) {
   throw new DuplicateSkuException(sku);
  }

  Product product = new Product();

  apply(product, r);

  Product saved = repository.save(product);

  // Record CREATE audit
  auditService.recordAudit(
          saved.getId(),
          "CREATE",
          null,
          toJson(snapshot(saved)),
          getPerformedBy(),
          getTraceId()
  );

  return ProductResponse.from(saved);
 }

 // Update product
 public ProductResponse update(Long id, ProductRequest r) {

  Product product = repository.findById(id)
          .orElseThrow(() -> new ProductNotFoundException(id));

  String sku = r.sku().trim();

  repository.findBySkuIgnoreCase(sku)
          .filter(existing -> !existing.getId().equals(id))
          .ifPresent(existing -> {
           throw new DuplicateSkuException(sku);
          });

  // Capture old values before modifying the entity
  Map<String, Object> oldValues = snapshot(product);

  apply(product, r);

  Product updated = repository.save(product);

  // Record UPDATE audit
  auditService.recordAudit(
          updated.getId(),
          "UPDATE",
          toJson(oldValues),
          toJson(snapshot(updated)),
          getPerformedBy(),
          getTraceId()
  );

  return ProductResponse.from(updated);
 }

 // Soft delete product
 public void deactivate(Long id) {

  Product product = repository.findById(id)
          .orElseThrow(() -> new ProductNotFoundException(id));

  // Avoid duplicate audit records for repeated deactivation
  if (!product.isActive()) {
   return;
  }

  // Capture old values
  Map<String, Object> oldValues = snapshot(product);

  product.setActive(false);

  Product updated = repository.save(product);

  // Record DEACTIVATE audit
  auditService.recordAudit(
          updated.getId(),
          "DEACTIVATE",
          toJson(oldValues),
          toJson(snapshot(updated)),
          getPerformedBy(),
          getTraceId()
  );
 }

 // Map request DTO to entity
 private void apply(Product p, ProductRequest r) {

  p.setSku(r.sku().trim());
  p.setName(r.name().trim());
  p.setCategory(r.category().trim());
  p.setDescription(r.description());
  p.setPrice(r.price());
  p.setRating(r.rating());
  p.setBadge(r.badge());
  p.setImageUrl(r.imageUrl());
  p.setActive(r.active());
 }

 // Create a snapshot of product values
 private Map<String, Object> snapshot(Product p) {

  Map<String, Object> values = new LinkedHashMap<>();

  values.put("id", p.getId());
  values.put("sku", p.getSku());
  values.put("name", p.getName());
  values.put("category", p.getCategory());
  values.put("description", p.getDescription());
  values.put("price", p.getPrice());
  values.put("rating", p.getRating());
  values.put("badge", p.getBadge());
  values.put("imageUrl", p.getImageUrl());
  values.put("active", p.isActive());
  values.put("createdAt", p.getCreatedAt());
  values.put("updatedAt", p.getUpdatedAt());

  return values;
 }

 // Convert product snapshot to JSON
 private String toJson(Map<String, Object> values) {

  try {
   return objectMapper.writeValueAsString(values);
  } catch (JsonProcessingException e) {
   throw new IllegalStateException(
           "Unable to serialize product audit data", e
   );
  }
 }

 // Capture Keycloak username
 private String getPerformedBy() {

  Authentication authentication =
          SecurityContextHolder.getContext().getAuthentication();

  if (authentication instanceof JwtAuthenticationToken jwtAuth) {

   String username = jwtAuth.getToken()
           .getClaimAsString("preferred_username");

   if (username != null && !username.isBlank()) {
    return username;
   }
  }

  if (authentication != null && authentication.isAuthenticated()
          && !"anonymousUser".equals(authentication.getName())) {
   return authentication.getName();
  }

  return "SYSTEM";
 }

 // Capture distributed Trace ID from logging MDC
 private String getTraceId() {

  String traceId = MDC.get("traceId");

  if (traceId == null || traceId.isBlank()) {
   traceId = MDC.get("trace_id");
  }

  return traceId;
 }

 // Normalize search parameters
 private String normalize(String s) {

  return s == null || s.isBlank() ? null : s.trim();
 }
}
