package com.shopwise.product.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "PRODUCT_AUDIT")
public class ProductAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AUDIT_ID")
    private Long auditId;

    @Column(name = "PRODUCT_ID", nullable = false)
    private Long productId;

    @Column(name = "ACTION", nullable = false, length = 30)
    private String action;

    @Lob
    @Column(name = "OLD_VALUES")
    private String oldValues;

    @Lob
    @Column(name = "NEW_VALUES")
    private String newValues;

    @Column(name = "PERFORMED_BY", length = 150)
    private String performedBy;

    @Column(name = "PERFORMED_AT", nullable = false)
    private OffsetDateTime performedAt;

    @Column(name = "TRACE_ID", length = 64)
    private String traceId;

    protected ProductAudit() {
        // Required by JPA
    }

    public ProductAudit(
            Long productId,
            String action,
            String oldValues,
            String newValues,
            String performedBy,
            OffsetDateTime performedAt,
            String traceId) {

        this.productId = productId;
        this.action = action;
        this.oldValues = oldValues;
        this.newValues = newValues;
        this.performedBy = performedBy;
        this.performedAt = performedAt;
        this.traceId = traceId;
    }

    public Long getAuditId() {
        return auditId;
    }

    public Long getProductId() {
        return productId;
    }

    public String getAction() {
        return action;
    }

    public String getOldValues() {
        return oldValues;
    }

    public String getNewValues() {
        return newValues;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public OffsetDateTime getPerformedAt() {
        return performedAt;
    }

    public String getTraceId() {
        return traceId;
    }
}

