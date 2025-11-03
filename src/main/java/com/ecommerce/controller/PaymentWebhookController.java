package com.ecommerce.controller;

import com.ecommerce.dto.OrderResponse;
import com.ecommerce.dto.PaymentWebhookRequest;
import com.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * REST controller for handling payment webhook callbacks.
 */
@RestController
@RequestMapping("/api/payment-webhook")
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookController {

    private final OrderService orderService;

    @Value("${webhook.secret.key:default-secret-key-change-me}")
    private String webhookSecretKey;

    /**
     * Handles payment webhook callbacks from the payment processor.
     * 
     * Implements webhook authentication using a secret key in the header.
     *
     * @param secretKey the webhook secret key from header
     * @param request   the payment webhook payload
     * @return the updated order or error response
     */
    @PostMapping
    public ResponseEntity<?> handlePaymentWebhook(
            @RequestHeader(value = "X-Webhook-Secret", required = false) String secretKey,
            @Valid @RequestBody PaymentWebhookRequest request) {

        log.info("Received payment webhook for order: {} with status: {}",
            request.getOrderId(), request.getPaymentStatus());

        // Authenticate webhook request
        if (secretKey == null || !secretKey.equals(webhookSecretKey)) {
            log.warn("Unauthorized webhook attempt - invalid or missing secret key");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                    "error", "Unauthorized",
                    "message", "Invalid or missing webhook secret key"
                ));
        }

        try {
            UUID orderId = UUID.fromString(request.getOrderId());
            OrderResponse response = orderService.updatePaymentStatus(orderId, request.getPaymentStatus());

            log.info("Payment webhook processed successfully for order: {}", orderId);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid order ID format: {}", request.getOrderId());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "error", "Bad Request",
                    "message", "Invalid order ID format"
                ));
        } catch (Exception e) {
            log.error("Error processing payment webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "error", "Internal Server Error",
                    "message", e.getMessage()
                ));
        }
    }
}

