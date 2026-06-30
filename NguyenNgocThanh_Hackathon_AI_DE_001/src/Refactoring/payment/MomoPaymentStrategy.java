package Refactoring.payment;

/**
 * Concrete implementation for Momo payment method
 */
public class MomoPaymentStrategy implements PaymentStrategy {
    
    @Override
    public void processPayment(double amount, String userEmail) {
        System.out.println("Connecting to Momo API...");
        System.out.println("Processing payment of " + amount + " via Momo");
    }
    
    @Override
    public boolean isSupported(String paymentMethod) {
        return "MOMO".equals(paymentMethod);
    }
}

