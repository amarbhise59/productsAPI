package com.nt.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.nt.entity.Product;

public interface ProductService {

    Product create(Product product);

    Product getById(Long id);

    Page<Product> getAll(Pageable pageable);

    Product update(Long id, Product product);

    void delete(Long id);
}
