package com.example.bai2ss14.repository;

import com.example.bai2ss14.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
