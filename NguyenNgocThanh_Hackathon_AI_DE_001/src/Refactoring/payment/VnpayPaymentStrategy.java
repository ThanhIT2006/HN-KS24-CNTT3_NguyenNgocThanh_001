package Refactoring.payment;

/**
 * Concrete implementation for VNPay payment method
 */
public class VnpayPaymentStrategy implements PaymentStrategy {

    @Override
    public void processPayment(double amount, String userEmail) {
        System.out.println("Connecting to VNPay API...");
        System.out.println("Processing payment of " + amount + " via VNPay");
    }

    @Override
    public boolean isSupported(String paymentMethod) {
        return "VNPAY".equals(paymentMethod);
    }
}

