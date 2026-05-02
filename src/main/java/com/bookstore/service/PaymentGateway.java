package com.bookstore.service;

import org.springframework.stereotype.Component;

/**
 * Mock PaymentGateway.
 * In a production system, this would integrate with Stripe, PayPal, etc.
 * This mock simulates a successful charge for amounts > 0.
 */
@Component
public class PaymentGateway {

    private static final double MOCK_FAILURE_THRESHOLD = 0.0;

    /**
     * Charges a credit card for the given amount.
     * This is called by OrderService.processOrder() before saving the order.
     *
     * @param amount the amount to charge in USD
     * @return true if the charge was successful, false otherwise
     */
    public boolean chargeCreditCard(double amount) {
        System.out.println("[PaymentGateway] Attempting to charge credit card: $" + amount);

        if (amount <= MOCK_FAILURE_THRESHOLD) {
            System.out.println("[PaymentGateway] Charge FAILED — invalid amount.");
            return false;
        }

        // Simulate external payment processor call
        boolean paymentSuccessful = simulatePaymentProcessor(amount);

        if (paymentSuccessful) {
            System.out.println("[PaymentGateway] Charge SUCCESSFUL for $" + amount);
        } else {
            System.out.println("[PaymentGateway] Charge FAILED — processor declined.");
        }

        return paymentSuccessful;
    }

    private boolean simulatePaymentProcessor(double amount) {
        // Mock: always succeeds for valid amounts in this simulation
        return amount > 0;
    }
}