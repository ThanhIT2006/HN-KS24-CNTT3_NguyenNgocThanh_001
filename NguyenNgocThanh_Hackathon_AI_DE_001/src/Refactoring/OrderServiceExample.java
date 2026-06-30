import Refactoring.factory.*;
import Refactoring.payment.*;
import Refactoring.voucher.*;
import Refactoring.notification.*;

/**
 * EXAMPLE USAGE: How to use the refactored OrderService
 * 
 * This demonstrates how the system is now OPEN FOR EXTENSION
 * and CLOSED FOR MODIFICATION (Open/Closed Principle)
 */
public class OrderServiceExample {
    
    public static void main(String[] args) {
        System.out.println("=== REFACTORED ORDER SERVICE EXAMPLE ===\n");
        
        // Example 1: Basic checkout with Momo payment and Email notification
        exampleBasicCheckout();
        
        System.out.println("\n-------------------------------------------\n");
        
        // Example 2: Checkout with VIP voucher and SMS notification
        exampleCheckoutWithVoucherAndSms();
        
        System.out.println("\n-------------------------------------------\n");
        
        // Example 3: Checkout with FreeShip voucher and new ZaloPay payment
        exampleNewPaymentMethodZaloPay();
        
        System.out.println("\n-------------------------------------------\n");
        
        // Example 4: How to add a new voucher type without modifying OrderService
        exampleAddingNewVoucher();
    }
    
    private static void exampleBasicCheckout() {
        System.out.println("Example 1: Basic checkout with Momo payment (Email notification)\n");
        
        // Create order components
        Cart cart = new Cart();
        cart.addItem(new Item(100000, 2)); // 200,000
        cart.addItem(new Item(50000, 1));  // 50,000
        
        User user = new User("customer@email.com", 1);
        
        // Create order service with default Email notification
        OrderService service = new OrderService();
        
        // Checkout
        Order order = service.checkout(cart, user, "MOMO", null);
        System.out.println("Order created: " + order);
    }
    
    private static void exampleCheckoutWithVoucherAndSms() {
        System.out.println("Example 2: Checkout with VIP voucher (Email notification)\n");
        
        Cart cart = new Cart();
        cart.addItem(new Item(100000, 1));
        
        User user = new User("vip@email.com", 1);
        
        OrderService service = new OrderService();
        
        // Checkout with VIP voucher
        Order order = service.checkout(cart, user, "VNPAY", "VIP2024");
        System.out.println("Order created with VIP voucher: " + order);
        System.out.println("Expected price: 80,000 (20% discount)\n");
    }
    
    private static void exampleNewPaymentMethodZaloPay() {
        System.out.println("Example 3: Checkout with new ZaloPay payment method\n");
        System.out.println("NOTE: ZaloPay was added WITHOUT modifying OrderService!\n");
        
        Cart cart = new Cart();
        cart.addItem(new Item(150000, 1));
        
        User user = new User("user@email.com", 1);
        
        OrderService service = new OrderService();
        
        // Checkout with ZaloPay - NEW PAYMENT METHOD works immediately!
        Order order = service.checkout(cart, user, "ZALOPAY", "FREESHIP");
        System.out.println("Order created with ZaloPay: " + order);
        System.out.println("Expected price: 120,000 (150,000 - 30,000 freeship)\n");
    }
    
    private static void exampleAddingNewVoucher() {
        System.out.println("Example 4: How to add a new voucher type\n");
        System.out.println("To add a new voucher type (e.g., 'SUMMER50' for 50% discount):\n");
        System.out.println("Step 1: Create a new class implementing VoucherStrategy:");
        System.out.println("  public class SummerVoucherStrategy implements VoucherStrategy {");
        System.out.println("    public double applyDiscount(double amount) {");
        System.out.println("      return amount * 0.5; // 50% discount");
        System.out.println("    }");
        System.out.println("    public boolean isApplicable(String voucherCode) {");
        System.out.println("      return voucherCode != null && voucherCode.startsWith(\"SUMMER\");");
        System.out.println("    }");
        System.out.println("  }\n");
        System.out.println("Step 2: Register it in VoucherStrategyFactory static block:");
        System.out.println("  registerStrategy(new SummerVoucherStrategy());\n");
        System.out.println("THAT'S IT! OrderService.java remains unchanged!");
        System.out.println("\nSame process applies for:");
        System.out.println("  - New Payment Methods (implement PaymentStrategy)");
        System.out.println("  - New Notification Methods (implement NotificationStrategy)");
    }
}

