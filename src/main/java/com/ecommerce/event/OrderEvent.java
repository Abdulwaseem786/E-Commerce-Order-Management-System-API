package com.ecommerce.event;

import com.ecommerce.model.Order;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.PaymentStatus;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Base class for order-related events.
 */
public abstract class OrderEvent extends ApplicationEvent {

    @Getter
    protected final Order order;

    protected OrderEvent(Order order) {
        super(order);
        this.order = order;
    }

    /**
     * Event published when a new order is created.
     */
    public static class OrderCreated extends OrderEvent {
        public OrderCreated(Order order) {
            super(order);
        }
    }

    /**
     * Event published when an order's status changes.
     */
    @Getter
    public static class OrderStatusChanged extends OrderEvent {
        private final OrderStatus oldStatus;

        public OrderStatusChanged(Order order, OrderStatus oldStatus) {
            super(order);
            this.oldStatus = oldStatus;
        }
    }

    /**
     * Event published when an order's payment status changes.
     */
    @Getter
    public static class PaymentStatusChanged extends OrderEvent {
        private final PaymentStatus oldPaymentStatus;

        public PaymentStatusChanged(Order order, PaymentStatus oldPaymentStatus) {
            super(order);
            this.oldPaymentStatus = oldPaymentStatus;
        }
    }
}

