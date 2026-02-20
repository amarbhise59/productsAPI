package com.nt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.nt.entity.Product;
import com.nt.repository.ProductRepository;
import com.nt.service.ProductService;

import java.time.LocalDateTime;

@Service
public class ProductServiceImpl implements ProductService {
    
    @Autowired
    private ProductRepository productRepository;

    // Constructor injection
    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ---------------- CREATE ----------------
    @Override
    public Product create(Product product) {
        return productRepository.save(product);
    }

    // ---------------- GET BY ID ----------------
    @Override
    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    // ---------------- GET ALL ----------------
    @Override
    public Page<Product> getAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    // ---------------- UPDATE ----------------
    @Override
    public Product update(Long id, Product product) {
        Product existing = getById(id);

        // Update all fields
        existing.setProductName(product.getProductName());
        existing.setDescription(product.getDescription());
        existing.setPrice(product.getPrice());
        existing.setModifiedBy(product.getModifiedBy());
        existing.setModifiedOn(product.getModifiedOn() != null ? product.getModifiedOn() : LocalDateTime.now());

        return productRepository.save(existing);
    }

    // ---------------- DELETE ----------------
    @Override
    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}