package com.ecommerce.service;

import com.ecommerce.dto.ProductRequest;
import com.ecommerce.dto.ProductResponse;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing products.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Creates a new product.
     *
     * @param request the product creation request
     * @return the created product
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creating new product: {}", request.getName());

        Product product = Product.builder()
            .name(request.getName())
            .description(request.getDescription())
            .price(request.getPrice())
            .quantity(request.getQuantity())
            .build();

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());

        return mapToResponse(savedProduct);
    }

    /**
     * Retrieves all products with optional filtering.
     *
     * @param inStockOnly whether to filter for in-stock products only
     * @param pageable    pagination information
     * @return page of products
     */
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(boolean inStockOnly, Pageable pageable) {
        log.info("Fetching products (inStockOnly: {}, page: {}, size: {})",
            inStockOnly, pageable.getPageNumber(), pageable.getPageSize());

        Page<Product> products = inStockOnly
            ? productRepository.findAllInStock(pageable)
            : productRepository.findAll(pageable);

        return products.map(this::mapToResponse);
    }

    /**
     * Retrieves a product by ID.
     *
     * @param id the product ID
     * @return the product
     * @throws ResourceNotFoundException if product not found
     */
    @Transactional(readOnly = true)
    public ProductResponse getProductById(UUID id) {
        log.info("Fetching product with ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        return mapToResponse(product);
    }

    /**
     * Updates an existing product.
     *
     * @param id      the product ID
     * @param request the update request
     * @return the updated product
     * @throws ResourceNotFoundException if product not found
     */
    @Transactional
    public ProductResponse updateProduct(UUID id, ProductRequest request) {
        log.info("Updating product with ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());

        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully: {}", id);

        return mapToResponse(updatedProduct);
    }

    /**
     * Deletes a product.
     *
     * @param id the product ID
     * @throws ResourceNotFoundException if product not found
     */
    @Transactional
    public void deleteProduct(UUID id) {
        log.info("Deleting product with ID: {}", id);

        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", "id", id);
        }

        productRepository.deleteById(id);
        log.info("Product deleted successfully: {}", id);
    }

    /**
     * Maps a Product entity to ProductResponse DTO.
     */
    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
            .id(product.getId())
            .name(product.getName())
            .description(product.getDescription())
            .price(product.getPrice())
            .quantity(product.getQuantity())
            .inStock(product.isInStock())
            .createdAt(product.getCreatedAt())
            .updatedAt(product.getUpdatedAt())
            .build();
    }
}

