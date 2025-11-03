package com.ecommerce.service;

import com.ecommerce.dto.OrderRequest;
import com.ecommerce.dto.OrderResponse;
import com.ecommerce.dto.OrderStatusUpdateRequest;
import com.ecommerce.event.OrderEvent;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.InvalidOperationException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.PaymentStatus;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service layer for Order Management - handles all order-related business logic.
 * 
 * Responsibilities:
 * - Create orders with automatic stock validation and deduction
 * - Update order status with validation (only valid transitions allowed)
 * - Process payment webhooks from external payment processors
 * - Publish events for email notifications (event-driven architecture)
 * 
 * Key Design Patterns:
 * - Transaction Management: @Transactional ensures ACID compliance
 * - Event Publisher Pattern: Decouples order logic from notification logic
 * - Repository Pattern: Abstracts database operations
 */
@Service
@RequiredArgsConstructor  // Lombok: Auto-generates constructor for dependency injection
@Slf4j                    // Lombok: Provides logger for debugging
public class OrderService {

    // Dependencies (auto-injected by Spring via constructor)
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ApplicationEventPublisher eventPublisher;  // Publishes events for async email sending

    /**
     * Creates a new order.
     *
     * @param request the order creation request
     * @return the created order
     * @throws ResourceNotFoundException   if product not found
     * @throws InsufficientStockException if insufficient stock
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating new order for customer: {}", request.getCustomerId());

        // Validate and prepare order items
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (OrderRequest.OrderItemRequest itemRequest : request.getProducts()) {
            UUID productId = UUID.fromString(itemRequest.getProductId());
            Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

            // Check stock availability
            if (!product.hasStock(itemRequest.getQuantity())) {
                throw new InsufficientStockException(
                    String.format("Insufficient stock for product '%s'. Available: %d, Requested: %d",
                        product.getName(), product.getQuantity(), itemRequest.getQuantity())
                );
            }

            // Reduce stock
            product.reduceStock(itemRequest.getQuantity());
            productRepository.save(product);

            // Create order item
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            OrderItem orderItem = OrderItem.builder()
                .productId(product.getId())
                .productName(product.getName())
                .unitPrice(product.getPrice())
                .quantity(itemRequest.getQuantity())
                .subtotal(subtotal)
                .build();

            orderItems.add(orderItem);
            totalPrice = totalPrice.add(subtotal);
        }

        // Create order
        Order order = Order.builder()
            .customerId(request.getCustomerId())
            .totalPrice(totalPrice)
            .status(OrderStatus.PENDING)
            .paymentStatus(PaymentStatus.UNPAID)
            .items(new ArrayList<>())
            .build();

        // Add items to order
        for (OrderItem item : orderItems) {
            order.addItem(item);
        }

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully with ID: {}", savedOrder.getId());

        // Publish order confirmation event
        eventPublisher.publishEvent(new OrderEvent.OrderCreated(savedOrder));

        return mapToResponse(savedOrder);
    }

    /**
     * Retrieves all orders with optional filtering.
     *
     * @param status        optional order status filter
     * @param paymentStatus optional payment status filter
     * @param pageable      pagination information
     * @return page of orders
     */
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(OrderStatus status, PaymentStatus paymentStatus, Pageable pageable) {
        log.info("Fetching orders (status: {}, paymentStatus: {}, page: {}, size: {})",
            status, paymentStatus, pageable.getPageNumber(), pageable.getPageSize());

        Page<Order> orders;

        if (status != null && paymentStatus != null) {
            orders = orderRepository.findByStatusAndPaymentStatus(status, paymentStatus, pageable);
        } else if (status != null) {
            orders = orderRepository.findByStatus(status, pageable);
        } else if (paymentStatus != null) {
            orders = orderRepository.findByPaymentStatus(paymentStatus, pageable);
        } else {
            orders = orderRepository.findAll(pageable);
        }

        return orders.map(this::mapToResponse);
    }

    /**
     * Retrieves an order by ID.
     *
     * @param id the order ID
     * @return the order
     * @throws ResourceNotFoundException if order not found
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID id) {
        log.info("Fetching order with ID: {}", id);

        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));

        return mapToResponse(order);
    }

    /**
     * Updates the status of an order.
     *
     * @param id      the order ID
     * @param request the status update request
     * @return the updated order
     * @throws ResourceNotFoundException    if order not found
     * @throws InvalidOperationException if status transition is invalid
     */
    @Transactional
    public OrderResponse updateOrderStatus(UUID id, OrderStatusUpdateRequest request) {
        log.info("Updating order status for ID: {} to {}", id, request.getStatus());

        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));

        // Validate status transition
        if (!order.canTransitionTo(request.getStatus())) {
            throw new InvalidOperationException(
                String.format("Cannot transition order from %s to %s", order.getStatus(), request.getStatus())
            );
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(request.getStatus());
        Order updatedOrder = orderRepository.save(order);
        log.info("Order status updated successfully: {}", id);

        // Publish status change event
        eventPublisher.publishEvent(new OrderEvent.OrderStatusChanged(updatedOrder, oldStatus));

        return mapToResponse(updatedOrder);
    }

    /**
     * Updates the payment status of an order (called by webhook).
     *
     * @param orderId       the order ID
     * @param paymentStatus the new payment status
     * @return the updated order
     * @throws ResourceNotFoundException if order not found
     * @throws InvalidOperationException if payment status update is invalid
     */
    @Transactional
    public OrderResponse updatePaymentStatus(UUID orderId, PaymentStatus paymentStatus) {
        log.info("Updating payment status for order: {} to {}", orderId, paymentStatus);

        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Validate payment status update
        if (!order.canUpdatePaymentStatus(paymentStatus)) {
            throw new InvalidOperationException(
                String.format("Cannot update payment status for order in status %s with payment status %s",
                    order.getStatus(), order.getPaymentStatus())
            );
        }

        PaymentStatus oldPaymentStatus = order.getPaymentStatus();
        order.setPaymentStatus(paymentStatus);
        Order updatedOrder = orderRepository.save(order);
        log.info("Payment status updated successfully: {}", orderId);

        // Publish payment status change event
        eventPublisher.publishEvent(new OrderEvent.PaymentStatusChanged(updatedOrder, oldPaymentStatus));

        return mapToResponse(updatedOrder);
    }

    /**
     * Maps an Order entity to OrderResponse DTO.
     */
    private OrderResponse mapToResponse(Order order) {
        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems().stream()
            .map(item -> OrderResponse.OrderItemResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build())
            .toList();

        return OrderResponse.builder()
            .id(order.getId())
            .customerId(order.getCustomerId())
            .items(itemResponses)
            .totalPrice(order.getTotalPrice())
            .status(order.getStatus())
            .paymentStatus(order.getPaymentStatus())
            .createdAt(order.getCreatedAt())
            .updatedAt(order.getUpdatedAt())
            .build();
    }
}

