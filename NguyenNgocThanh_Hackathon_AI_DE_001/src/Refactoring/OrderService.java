import Refactoring.factory.*;
import Refactoring.payment.*;
import Refactoring.voucher.*;
import Refactoring.notification.*;

/**
 * Refactored OrderService following Open/Closed Principle
 * - Open for extension: Add new vouchers, payment methods, notifications without modification
 * - Closed for modification: Core checkout logic remains unchanged
 */
public class OrderService {
    private PaymentStrategy paymentStrategy;
    private VoucherStrategy voucherStrategy;
    private NotificationStrategy notificationStrategy;

    public OrderService() {
        this("EMAIL"); // Default notification method
    }

    public OrderService(String notificationType) {
        this.notificationStrategy = NotificationStrategyFactory.getStrategy(notificationType);
    }

    public Order checkout(Cart cart, User user, String paymentMethod, String voucherCode) {
        validateUser(user);

        // Step 1: Calculate subtotal
        double subtotal = calculateSubtotal(cart);

        // Step 2: Apply voucher discount (extensible via Strategy)
        double total = applyVoucher(subtotal, voucherCode);

        // Step 3: Process payment (extensible via Strategy)
        processPayment(paymentMethod, total, user.getEmail());

        // Step 4: Send notification (extensible via Strategy)
        sendOrderNotification(user.getEmail(), total);

        return new Order(user, total, "SUCCESS");
    }

    private void validateUser(User user) {
        if (user.getStatus() != 1) {
            throw new RuntimeException("User locked");
        }
    }

    /**
     * Calculates the subtotal before discounts
     * Core logic that remains unchanged
     */
    private double calculateSubtotal(Cart cart) {
        double total = 0;
        for (Item i : cart.getItems()) {
            total += i.getPrice() * i.getQuantity();
        }
        return total;
    }

    /**
     * Applies voucher discount using strategy pattern
     * NEW vouchers can be added by creating new VoucherStrategy implementations
     */
    private double applyVoucher(double amount, String voucherCode) {
        if (voucherCode == null) {
            return amount;
        }

        VoucherStrategy strategy = VoucherStrategyFactory.getStrategy(voucherCode);
        if (strategy == null) {
            return amount; // No applicable voucher
        }

        return strategy.applyDiscount(amount);
    }

    /**
     * Processes payment using strategy pattern
     * NEW payment methods can be added by creating new PaymentStrategy implementations
     */
    private void processPayment(String paymentMethod, double amount, String userEmail) {
        PaymentStrategy strategy = PaymentStrategyFactory.getStrategy(paymentMethod);
        strategy.processPayment(amount, userEmail);
    }

    /**
     * Sends order notification using strategy pattern
     * NEW notification methods can be added by creating new NotificationStrategy implementations
     */
    private void sendOrderNotification(String recipient, double amount) {
        notificationStrategy.sendNotification(recipient, "Order confirmation for amount: " + amount);
    }
}
