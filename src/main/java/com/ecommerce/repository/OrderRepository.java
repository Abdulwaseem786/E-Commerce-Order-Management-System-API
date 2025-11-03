package com.ecommerce.repository;

import com.ecommerce.model.Order;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository interface for Order entity operations.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    /**
     * Finds all orders with pagination support.
     *
     * @param pageable pagination information
     * @return page of all orders
     */
    Page<Order> findAll(Pageable pageable);

    /**
     * Finds orders by status.
     *
     * @param status   the order status to filter by
     * @param pageable pagination information
     * @return page of orders with the specified status
     */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    /**
     * Finds orders by payment status.
     *
     * @param paymentStatus the payment status to filter by
     * @param pageable      pagination information
     * @return page of orders with the specified payment status
     */
    Page<Order> findByPaymentStatus(PaymentStatus paymentStatus, Pageable pageable);

    /**
     * Finds orders by both status and payment status.
     *
     * @param status        the order status to filter by
     * @param paymentStatus the payment status to filter by
     * @param pageable      pagination information
     * @return page of orders matching both criteria
     */
    Page<Order> findByStatusAndPaymentStatus(OrderStatus status, PaymentStatus paymentStatus, Pageable pageable);
}

