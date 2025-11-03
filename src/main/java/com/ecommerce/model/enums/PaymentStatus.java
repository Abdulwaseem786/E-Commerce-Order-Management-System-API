package com.ecommerce.model.enums;

/**
 * Enumeration of possible payment statuses.
 */
public enum PaymentStatus {
    /**
     * Payment has not been received.
     */
    UNPAID,

    /**
     * Payment has been successfully received.
     */
    PAID,

    /**
     * Payment attempt failed.
     */
    FAILED
}

