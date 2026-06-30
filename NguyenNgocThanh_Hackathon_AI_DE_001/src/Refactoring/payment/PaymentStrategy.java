package Refactoring.payment;

/**
 * Strategy interface for payment processing
 * Allows adding new payment methods without modifying existing code
 */
public interface PaymentStrategy {
    void processPayment(double amount, String userEmail);
    boolean isSupported(String paymentMethod);
}

