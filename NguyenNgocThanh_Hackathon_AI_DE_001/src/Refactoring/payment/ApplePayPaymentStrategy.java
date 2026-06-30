package Refactoring.payment;

/**
 * EXAMPLE: How to add a new payment method (e.g., ApplePay)
 * 
 * To add this new payment method, we ONLY need to:
 * 1. Create this new class (no modification to existing code)
 * 2. Register it in PaymentStrategyFactory
 * 
 * The core OrderService logic remains UNCHANGED
 */
public class ApplePayPaymentStrategy implements PaymentStrategy {
    
    @Override
    public void processPayment(double amount, String userEmail) {
        System.out.println("Connecting to Apple Pay API...");
        System.out.println("Processing payment of " + amount + " via Apple Pay");
    }
    
    @Override
    public boolean isSupported(String paymentMethod) {
        return "APPLEPAY".equals(paymentMethod);
    }
}

