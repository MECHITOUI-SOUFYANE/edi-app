package org.local.edi.repository;

import org.local.edi.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find product by business code
    Optional<Product> findByCode(String code);

    // Check existence
    boolean existsByCode(String code);
}
