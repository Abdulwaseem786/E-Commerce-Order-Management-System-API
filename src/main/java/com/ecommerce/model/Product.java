package com.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Product entity representing items available for purchase in the e-commerce system.
 */
@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_product_name", columnList = "name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @NotBlank(message = "Product name is required")
    @Size(min = 1, max = 255, message = "Product name must be between 1 and 255 characters")
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    @Column(nullable = false)
    private Integer quantity;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Checks if the product is in stock.
     * 
     * @return true if quantity > 0, false otherwise
     */
    public boolean isInStock() {
        return quantity != null && quantity > 0;
    }

    /**
     * Checks if sufficient quantity is available.
     * 
     * @param requestedQuantity the quantity to check
     * @return true if sufficient stock is available
     */
    public boolean hasStock(int requestedQuantity) {
        return quantity != null && quantity >= requestedQuantity;
    }

    /**
     * Reduces the stock quantity.
     * 
     * @param amount the amount to reduce
     * @throws IllegalArgumentException if insufficient stock
     */
    public void reduceStock(int amount) {
        if (!hasStock(amount)) {
            throw new IllegalArgumentException(
                String.format("Insufficient stock for product %s. Available: %d, Requested: %d",
                    name, quantity, amount)
            );
        }
        this.quantity -= amount;
    }

    /**
     * Increases the stock quantity.
     * 
     * @param amount the amount to increase
     */
    public void increaseStock(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        this.quantity += amount;
    }
}

