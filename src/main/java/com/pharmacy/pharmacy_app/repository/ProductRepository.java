package com.pharmacy.pharmacy_app.repository;

import com.pharmacy.pharmacy_app.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}