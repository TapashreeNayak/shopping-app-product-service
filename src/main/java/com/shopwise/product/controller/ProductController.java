package com.shopwise.product.controller;
import com.shopwise.product.dto.*;
import com.shopwise.product.service.AuditService;
import com.shopwise.product.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private final ProductService service;
    private final AuditService auditService;
;

 public ProductController(ProductService service, AuditService auditService){
     this.auditService = auditService;
     this.service=service;
 }
 @GetMapping
 public List<ProductResponse> getProducts(@RequestParam(required=false) String category,
                                          @RequestParam(required=false) String search
                                          ){
     log.info("Product API invoked");
     return service.findProducts(category,search);
 }

 @GetMapping("/{id}")
 public ProductResponse getProduct(@PathVariable Long id){

     return service.findById(id);
 }
 @PreAuthorize("hasRole('ADMIN')")
 @PostMapping
 @ResponseStatus(HttpStatus.CREATED)
 public ProductResponse create(@Valid @RequestBody ProductRequest request){

     return service.create(request);
 }

 @PreAuthorize("hasRole('ADMIN')")
 @PutMapping("/{id}")
 public ProductResponse update(@PathVariable Long id,@Valid @RequestBody ProductRequest request){
           return service.update(id,request);
 }
 @PreAuthorize("hasRole('ADMIN')")
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void deactivate(@PathVariable Long id){

     service.deactivate(id);
 }

    @GetMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProductAuditResponse> getAuditHistory(
            @PathVariable Long id) {

        return auditService.getAuditHistory(id);
    }
}
