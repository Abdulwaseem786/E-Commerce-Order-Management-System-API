package com.ecommerce.repository;

import com.ecommerce.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository interface for Product entity operations.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    /**
     * Finds all products that are in stock (quantity > 0).
     *
     * @param pageable pagination information
     * @return page of products in stock
     */
    @Query("SELECT p FROM Product p WHERE p.quantity > 0")
    Page<Product> findAllInStock(Pageable pageable);

    /**
     * Finds all products with pagination support.
     *
     * @param pageable pagination information
     * @return page of all products
     */
    Page<Product> findAll(Pageable pageable);
}

