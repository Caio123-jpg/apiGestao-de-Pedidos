package com.api.apigestorpedidos.Repositories;

import com.api.apigestorpedidos.Domain.Product.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> id(Long id);
}
