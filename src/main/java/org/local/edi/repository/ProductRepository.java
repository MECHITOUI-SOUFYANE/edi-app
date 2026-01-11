package org.local.edi.repository;

import org.local.edi.entity.Product;
import org.local.edi.entity.ProductId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, ProductId> {

}
