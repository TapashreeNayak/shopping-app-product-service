package com.shopwise.product.repository;

import com.shopwise.product.domain.ProductAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductAuditRepository
        extends JpaRepository<ProductAudit, Long> {

    List<ProductAudit> findByProductIdOrderByPerformedAtDesc(
            Long productId
    );

}

