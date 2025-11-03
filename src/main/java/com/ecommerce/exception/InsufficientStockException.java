package com.ecommerce.exception;

/**
 * Exception thrown when there is insufficient stock for an order.
 */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }
}

