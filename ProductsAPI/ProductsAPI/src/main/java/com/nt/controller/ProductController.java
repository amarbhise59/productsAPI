package com.nt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.nt.dto.ProductRequest;
import com.nt.dto.ProductResponse;
import com.nt.entity.Product;
import com.nt.service.ProductService;

import jakarta.validation.Valid;
import java.time.LocalDateTime;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/v1/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    // ---------------- HELPER METHOD ----------------
    private String getCurrentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetails) {
            return ((UserDetails) auth.getPrincipal()).getUsername();
        }
        return "UNKNOWN";
    }

    // ---------------- GET ALL PRODUCTS ----------------
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<ProductResponse>> getAll(Pageable pageable) {
        Page<Product> products = productService.getAll(pageable);
        Page<ProductResponse> response = products.map(p -> new ProductResponse(
                p.getId(),
                p.getProductName(),
                p.getDescription(),
                p.getPrice(),
                p.getItems() != null ? p.getItems().size() : 0,
                p.getCreatedOn(),
                p.getModifiedOn()
        ));
        return ResponseEntity.ok(response);
    }

    // ---------------- GET PRODUCT BY ID ----------------
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ProductResponse> get(@PathVariable Long id) {
        Product p = productService.getById(id);
        ProductResponse response = new ProductResponse(
                p.getId(),
                p.getProductName(),
                p.getDescription(),
                p.getPrice(),
                p.getItems() != null ? p.getItems().size() : 0,
                p.getCreatedOn(),
                p.getModifiedOn()
        );
        return ResponseEntity.ok(response);
    }

    // ---------------- CREATE PRODUCT ----------------
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> create(@RequestBody @Valid ProductRequest request) {
        Product product = new Product();
        product.setProductName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCreatedBy(getCurrentUsername());  // dynamically from JWT
        product.setCreatedOn(LocalDateTime.now());

        Product saved = productService.create(product);

        ProductResponse response = new ProductResponse(
                saved.getId(),
                saved.getProductName(),
                saved.getDescription(),
                saved.getPrice(),
                saved.getItems() != null ? saved.getItems().size() : 0,
                saved.getCreatedOn(),
                saved.getModifiedOn()
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ---------------- UPDATE PRODUCT ----------------
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @RequestBody @Valid ProductRequest request) {
        Product product = productService.getById(id);

        product.setProductName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setModifiedBy(getCurrentUsername());  // dynamically from JWT
        product.setModifiedOn(LocalDateTime.now());

        Product updated = productService.update(id, product);

        ProductResponse response = new ProductResponse(
                updated.getId(),
                updated.getProductName(),
                updated.getDescription(),
                updated.getPrice(),
                updated.getItems() != null ? updated.getItems().size() : 0,
                updated.getCreatedOn(),
                updated.getModifiedOn()
        );

        return ResponseEntity.ok(response);
    }

    // ---------------- DELETE PRODUCT ----------------
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}