package com.ecommerce.listener;

import com.ecommerce.event.OrderEvent;
import com.ecommerce.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Listener for order events that triggers email notifications.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final EmailService emailService;

    /**
     * Handles order created events.
     * Sends order confirmation email to the customer.
     */
    @EventListener
    public void handleOrderCreated(OrderEvent.OrderCreated event) {
        log.info("Handling OrderCreated event for order: {}", event.getOrder().getId());

        // In a real application, you would fetch the customer's email from a customer service
        // For this demo, we'll construct a mock email
        String customerEmail = "customer" + event.getOrder().getCustomerId() + "@example.com";

        emailService.sendOrderConfirmationEmail(event.getOrder(), customerEmail);
    }

    /**
     * Handles order status changed events.
     * Sends status update email to the customer.
     */
    @EventListener
    public void handleOrderStatusChanged(OrderEvent.OrderStatusChanged event) {
        log.info("Handling OrderStatusChanged event for order: {} (from {} to {})",
            event.getOrder().getId(), event.getOldStatus(), event.getOrder().getStatus());

        // In a real application, you would fetch the customer's email from a customer service
        String customerEmail = "customer" + event.getOrder().getCustomerId() + "@example.com";

        emailService.sendOrderStatusEmail(event.getOrder(), customerEmail, event.getOldStatus());
    }

    /**
     * Handles payment status changed events.
     * Sends payment status update email to the customer.
     */
    @EventListener
    public void handlePaymentStatusChanged(OrderEvent.PaymentStatusChanged event) {
        log.info("Handling PaymentStatusChanged event for order: {} (from {} to {})",
            event.getOrder().getId(), event.getOldPaymentStatus(), event.getOrder().getPaymentStatus());

        // In a real application, you would fetch the customer's email from a customer service
        String customerEmail = "customer" + event.getOrder().getCustomerId() + "@example.com";

        emailService.sendPaymentStatusEmail(event.getOrder(), customerEmail, event.getOldPaymentStatus());
    }
}

