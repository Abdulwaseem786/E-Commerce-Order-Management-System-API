package com.ecommerce.model.enums;

/**
 * Enumeration of possible order statuses.
 */
public enum OrderStatus {
    /**
     * Order has been placed and is awaiting processing.
     */
    PENDING,

    /**
     * Order has been completed and fulfilled.
     */
    COMPLETED,

    /**
     * Order has been canceled.
     */
    CANCELED
}

