package com.ecommerce.service;

import com.ecommerce.model.Order;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.PaymentStatus;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Service for sending email notifications via SendGrid.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    @Value("${sendgrid.api.key:}")
    private String sendGridApiKey;

    @Value("${sendgrid.from.email:noreply@ecommerce.com}")
    private String fromEmail;

    @Value("${sendgrid.from.name:E-Commerce Platform}")
    private String fromName;

    @Value("${email.enabled:false}")
    private boolean emailEnabled;

    /**
     * Sends order confirmation email.
     *
     * @param order        the order
     * @param customerEmail the customer's email address
     */
    @Async
    public void sendOrderConfirmationEmail(Order order, String customerEmail) {
        if (!emailEnabled) {
            log.info("Email notifications disabled. Skipping order confirmation email for order: {}", order.getId());
            return;
        }

        log.info("Sending order confirmation email for order: {}", order.getId());

        String subject = "Order Confirmation - Order #" + order.getId();
        String content = buildOrderConfirmationContent(order);

        sendEmail(customerEmail, subject, content);
    }

    /**
     * Sends payment status update email.
     *
     * @param order         the order
     * @param customerEmail the customer's email address
     * @param oldStatus     the previous payment status
     */
    @Async
    public void sendPaymentStatusEmail(Order order, String customerEmail, PaymentStatus oldStatus) {
        if (!emailEnabled) {
            log.info("Email notifications disabled. Skipping payment status email for order: {}", order.getId());
            return;
        }

        log.info("Sending payment status email for order: {} (status changed from {} to {})",
            order.getId(), oldStatus, order.getPaymentStatus());

        String subject = "Payment Update - Order #" + order.getId();
        String content = buildPaymentStatusContent(order, oldStatus);

        sendEmail(customerEmail, subject, content);
    }

    /**
     * Sends order status change email.
     *
     * @param order         the order
     * @param customerEmail the customer's email address
     * @param oldStatus     the previous order status
     */
    @Async
    public void sendOrderStatusEmail(Order order, String customerEmail, OrderStatus oldStatus) {
        if (!emailEnabled) {
            log.info("Email notifications disabled. Skipping order status email for order: {}", order.getId());
            return;
        }

        log.info("Sending order status email for order: {} (status changed from {} to {})",
            order.getId(), oldStatus, order.getStatus());

        String subject = "Order Status Update - Order #" + order.getId();
        String content = buildOrderStatusContent(order, oldStatus);

        sendEmail(customerEmail, subject, content);
    }

    /**
     * Sends an email using SendGrid.
     */
    private void sendEmail(String toEmail, String subject, String htmlContent) {
        try {
            Email from = new Email(fromEmail, fromName);
            Email to = new Email(toEmail);
            Content content = new Content("text/html", htmlContent);
            Mail mail = new Mail(from, subject, to, content);

            SendGrid sg = new SendGrid(sendGridApiKey);
            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());

            Response response = sg.api(request);

            if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
                log.info("Email sent successfully to: {} (Status: {})", toEmail, response.getStatusCode());
            } else {
                log.error("Failed to send email to: {} (Status: {}, Body: {})",
                    toEmail, response.getStatusCode(), response.getBody());
            }

        } catch (IOException ex) {
            log.error("Error sending email to: {}", toEmail, ex);
        }
    }

    /**
     * Builds order confirmation email content.
     */
    private String buildOrderConfirmationContent(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body>");
        sb.append("<h2>Thank you for your order!</h2>");
        sb.append("<p>Your order has been successfully placed.</p>");
        sb.append("<h3>Order Details:</h3>");
        sb.append("<ul>");
        sb.append("<li><strong>Order ID:</strong> ").append(order.getId()).append("</li>");
        sb.append("<li><strong>Total Price:</strong> $").append(order.getTotalPrice()).append("</li>");
        sb.append("<li><strong>Status:</strong> ").append(order.getStatus()).append("</li>");
        sb.append("<li><strong>Payment Status:</strong> ").append(order.getPaymentStatus()).append("</li>");
        sb.append("</ul>");
        sb.append("<h3>Items:</h3>");
        sb.append("<ul>");
        order.getItems().forEach(item ->
            sb.append("<li>")
                .append(item.getProductName())
                .append(" x ").append(item.getQuantity())
                .append(" - $").append(item.getSubtotal())
                .append("</li>")
        );
        sb.append("</ul>");
        sb.append("<p>We'll notify you when your payment is processed.</p>");
        sb.append("</body></html>");
        return sb.toString();
    }

    /**
     * Builds payment status email content.
     */
    private String buildPaymentStatusContent(Order order, PaymentStatus oldStatus) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body>");
        sb.append("<h2>Payment Status Update</h2>");
        sb.append("<p>The payment status for your order has been updated.</p>");
        sb.append("<h3>Order Details:</h3>");
        sb.append("<ul>");
        sb.append("<li><strong>Order ID:</strong> ").append(order.getId()).append("</li>");
        sb.append("<li><strong>Previous Payment Status:</strong> ").append(oldStatus).append("</li>");
        sb.append("<li><strong>Current Payment Status:</strong> ").append(order.getPaymentStatus()).append("</li>");
        sb.append("<li><strong>Total Price:</strong> $").append(order.getTotalPrice()).append("</li>");
        sb.append("</ul>");

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            sb.append("<p style='color: green;'><strong>Your payment has been successfully processed!</strong></p>");
        } else if (order.getPaymentStatus() == PaymentStatus.FAILED) {
            sb.append("<p style='color: red;'><strong>Your payment has failed. Please try again or contact support.</strong></p>");
        }

        sb.append("</body></html>");
        return sb.toString();
    }

    /**
     * Builds order status email content.
     */
    private String buildOrderStatusContent(Order order, OrderStatus oldStatus) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body>");
        sb.append("<h2>Order Status Update</h2>");
        sb.append("<p>The status of your order has been updated.</p>");
        sb.append("<h3>Order Details:</h3>");
        sb.append("<ul>");
        sb.append("<li><strong>Order ID:</strong> ").append(order.getId()).append("</li>");
        sb.append("<li><strong>Previous Status:</strong> ").append(oldStatus).append("</li>");
        sb.append("<li><strong>Current Status:</strong> ").append(order.getStatus()).append("</li>");
        sb.append("<li><strong>Total Price:</strong> $").append(order.getTotalPrice()).append("</li>");
        sb.append("</ul>");

        if (order.getStatus() == OrderStatus.COMPLETED) {
            sb.append("<p style='color: green;'><strong>Your order has been completed!</strong></p>");
        } else if (order.getStatus() == OrderStatus.CANCELED) {
            sb.append("<p style='color: orange;'><strong>Your order has been canceled.</strong></p>");
        }

        sb.append("</body></html>");
        return sb.toString();
    }
}

