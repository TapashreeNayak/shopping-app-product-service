package com.shopwise.product.dto;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.OffsetDateTime;

public record ProductAuditResponse(

        Long auditId,

        Long productId,

        String action,

        JsonNode oldValues,

        JsonNode newValues,

        String performedBy,

        OffsetDateTime performedAt,

        String traceId

) {}

