package Refactoring.payment;

/**
 * Concrete implementation for ZaloPay payment method
 * NEW FEATURE: Can be added without modifying OrderService
 */
public class ZaloPayPaymentStrategy implements PaymentStrategy {
    
    @Override
    public void processPayment(double amount, String userEmail) {
        System.out.println("Connecting to ZaloPay API...");
        System.out.println("Processing payment of " + amount + " via ZaloPay");
    }
    
    @Override
    public boolean isSupported(String paymentMethod) {
        return "ZALOPAY".equals(paymentMethod);
    }
}

