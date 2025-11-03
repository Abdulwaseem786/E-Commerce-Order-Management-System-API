package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main application class for E-Commerce Order Management System.
 * 
 * This application provides:
 * - Product management APIs
 * - Order management APIs
 * - Payment webhook integration
 * - Event-driven email notifications via SendGrid
 */
@SpringBootApplication
@EnableAsync
public class EcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }
}

