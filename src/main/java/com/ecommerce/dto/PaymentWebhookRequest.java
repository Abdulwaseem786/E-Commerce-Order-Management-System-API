package com.ecommerce.dto;

import com.ecommerce.model.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for payment webhook payload.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentWebhookRequest {

    @NotNull(message = "Order ID is required")
    private String orderId;

    @NotNull(message = "Payment status is required")
    private PaymentStatus paymentStatus;
}

