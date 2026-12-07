
package com.shopwise.product.service;

import com.shopwise.product.domain.ProductAudit;
import com.shopwise.product.repository.ProductAuditRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

import com.shopwise.product.dto.ProductAuditResponse;
import com.shopwise.product.exception.ProductNotFoundException;
import com.shopwise.product.repository.ProductRepository;

import java.util.List;

import java.time.OffsetDateTime;

@Service
public class AuditService {

    private final ProductAuditRepository auditRepository;
    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public  AuditService(
            ProductAuditRepository auditRepository,
            ProductRepository productRepository,
            ObjectMapper objectMapper) {

        this.auditRepository = auditRepository;
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void recordAudit(
            Long productId,
            String action,
            String oldValues,
            String newValues,
            String performedBy,
            String traceId) {

        ProductAudit audit = new ProductAudit(
                productId,
                action,
                oldValues,
                newValues,
                performedBy,
                OffsetDateTime.now(),
                traceId
        );

        auditRepository.save(audit);
    }

    @Transactional(readOnly = true)
    public List<ProductAuditResponse> getAuditHistory(Long productId) {

        // Verify product exists (including inactive products)
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        return auditRepository
                .findByProductIdOrderByPerformedAtDesc(productId)
                .stream()
                .map(audit -> new ProductAuditResponse(
                        audit.getAuditId(),
                        audit.getProductId(),
                        audit.getAction(),
                        parseJson(audit.getOldValues()),
                        parseJson(audit.getNewValues()),
                        audit.getPerformedBy(),
                        audit.getPerformedAt(),
                        audit.getTraceId()
                ))
                .toList();
    }

    private JsonNode parseJson(String json) {

        if (json == null) {
            return null;
        }

        try {
            return objectMapper.readTree(json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Unable to parse product audit JSON", e
            );
        }
    }
}
