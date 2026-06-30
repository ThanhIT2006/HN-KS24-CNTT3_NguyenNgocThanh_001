package Refactoring;

import Refactoring.factory.*;
import Refactoring.payment.*;
import Refactoring.voucher.*;
import Refactoring.notification.*;

/**
 * Comprehensive Test Suite for Refactored OrderService
 * Demonstrates that all features work without modifying OrderService.java
 */
public class OrderServiceTest {

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║     REFACTORED ORDER SERVICE - COMPREHENSIVE TEST SUITE        ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

        // Test Suite 1: Basic Functionality
        testBasicCheckout();

        // Test Suite 2: Voucher Applications
        testVoucherApplications();

        // Test Suite 3: Payment Methods
        testPaymentMethods();

        // Test Suite 4: Notification Methods
        testNotificationMethods();

        // Test Suite 5: Advanced Scenarios
        testAdvancedScenarios();

        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    ✅ ALL TESTS PASSED!                       ║");
        System.out.println("║            OrderService maintains its core logic              ║");
        System.out.println("║     while supporting unlimited extension via Strategies      ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝");
    }

    // ==================== TEST SUITE 1: Basic Functionality ====================
    private static void testBasicCheckout() {
        System.out.println("\n═══ TEST SUITE 1: Basic Functionality ═══\n");

        // Test 1.1: Minimal checkout (no voucher, Email notification)
        System.out.println("Test 1.1: Minimal checkout (MOMO, no voucher)");
        Cart cart = new Cart();
        cart.addItem(new Item(100000, 1));
        User user = new User("customer@example.com", 1);

        OrderService service = new OrderService();
        Order order = service.checkout(cart, user, "MOMO", null);

        assert order.getTotalAmount() == 100000 : "Total should be 100000";
        System.out.println("✓ PASS: Total = " + order.getTotalAmount() + "\n");

        // Test 1.2: Multiple items
        System.out.println("Test 1.2: Multiple items in cart");
        cart = new Cart();
        cart.addItem(new Item(50000, 2));  // 100,000
        cart.addItem(new Item(25000, 4));  // 100,000

        service = new OrderService();
        order = service.checkout(cart, user, "VNPAY", null);

        assert order.getTotalAmount() == 200000 : "Total should be 200000";
        System.out.println("✓ PASS: Total = " + order.getTotalAmount() + "\n");
    }

    // ==================== TEST SUITE 2: Voucher Applications ====================
    private static void testVoucherApplications() {
        System.out.println("\n═══ TEST SUITE 2: Voucher Applications ═══\n");

        User user = new User("user@example.com", 1);

        // Test 2.1: VIP Voucher (20% discount)
        System.out.println("Test 2.1: VIP Voucher Strategy (20% discount)");
        Cart cart = new Cart();
        cart.addItem(new Item(100000, 1));

        VoucherStrategy vipVoucher = VoucherStrategyFactory.getStrategy("VIP2024");
        assert vipVoucher != null : "VIP Voucher should exist";
        assert vipVoucher.applyDiscount(100000) == 80000 : "VIP discount should be 20%";

        OrderService service = new OrderService();
        Order order = service.checkout(cart, user, "MOMO", "VIP2024");

        assert order.getTotalAmount() == 80000 : "Total should be 80000 after VIP discount";
        System.out.println("✓ PASS: 100,000 → 80,000 (20% off)\n");

        // Test 2.2: FreeShip Voucher (fixed -30,000)
        System.out.println("Test 2.2: FreeShip Voucher Strategy (Fixed -30,000)");
        cart = new Cart();
        cart.addItem(new Item(100000, 1));

        VoucherStrategy freeshipVoucher = VoucherStrategyFactory.getStrategy("FREESHIP2024");
        assert freeshipVoucher != null : "FreeShip Voucher should exist";
        assert freeshipVoucher.applyDiscount(100000) == 70000 : "FreeShip discount should be 30000";

        order = service.checkout(cart, user, "VNPAY", "FREESHIP2024");

        assert order.getTotalAmount() == 70000 : "Total should be 70000 after FreeShip discount";
        System.out.println("✓ PASS: 100,000 → 70,000 (-30,000)\n");

        // Test 2.3: Summer Voucher (50% discount) - EXAMPLE OF NEW FEATURE
        System.out.println("Test 2.3: Summer Voucher Strategy (50% discount) [NEW FEATURE]");
        cart = new Cart();
        cart.addItem(new Item(100000, 1));

        VoucherStrategy summerVoucher = VoucherStrategyFactory.getStrategy("SUMMER2024");
        assert summerVoucher != null : "Summer Voucher should exist";
        assert summerVoucher.applyDiscount(100000) == 50000 : "Summer discount should be 50%";

        order = service.checkout(cart, user, "MOMO", "SUMMER2024");

        assert order.getTotalAmount() == 50000 : "Total should be 50000 after Summer discount";
        System.out.println("✓ PASS: 100,000 → 50,000 (50% off)");
        System.out.println("✓ PASS: Summer Voucher added WITHOUT modifying OrderService!\n");

        // Test 2.4: No applicable voucher
        System.out.println("Test 2.4: Invalid voucher code");
        cart = new Cart();
        cart.addItem(new Item(100000, 1));

        order = service.checkout(cart, user, "MOMO", "INVALID");

        assert order.getTotalAmount() == 100000 : "Total should remain unchanged for invalid voucher";
        System.out.println("✓ PASS: Invalid voucher ignored, total = 100,000\n");
    }

    // ==================== TEST SUITE 3: Payment Methods ====================
    private static void testPaymentMethods() {
        System.out.println("\n═══ TEST SUITE 3: Payment Methods ═══\n");

        User user = new User("user@example.com", 1);
        Cart cart = new Cart();
        cart.addItem(new Item(100000, 1));
        OrderService service = new OrderService();

        // Test 3.1: MOMO Payment
        System.out.println("Test 3.1: MOMO Payment Method");
        PaymentStrategy momoPayment = PaymentStrategyFactory.getStrategy("MOMO");
        assert momoPayment != null : "MOMO payment should exist";
        assert momoPayment.isSupported("MOMO") : "MOMO should be supported";

        Order order = service.checkout(cart, user, "MOMO", null);
        assert order.getStatus().equals("SUCCESS") : "Order should be successful";
        System.out.println("✓ PASS: MOMO payment processed\n");

        // Test 3.2: VNPAY Payment
        System.out.println("Test 3.2: VNPAY Payment Method");
        PaymentStrategy vnpayPayment = PaymentStrategyFactory.getStrategy("VNPAY");
        assert vnpayPayment != null : "VNPAY payment should exist";
        assert vnpayPayment.isSupported("VNPAY") : "VNPAY should be supported";

        order = service.checkout(cart, user, "VNPAY", null);
        assert order.getStatus().equals("SUCCESS") : "Order should be successful";
        System.out.println("✓ PASS: VNPAY payment processed\n");

        // Test 3.3: ZALOPAY Payment - NEW FEATURE
        System.out.println("Test 3.3: ZALOPAY Payment Method [NEW FEATURE]");
        PaymentStrategy zaloPayPayment = PaymentStrategyFactory.getStrategy("ZALOPAY");
        assert zaloPayPayment != null : "ZALOPAY payment should exist";
        assert zaloPayPayment.isSupported("ZALOPAY") : "ZALOPAY should be supported";

        order = service.checkout(cart, user, "ZALOPAY", null);
        assert order.getStatus().equals("SUCCESS") : "Order should be successful";
        System.out.println("✓ PASS: ZALOPAY payment processed");
        System.out.println("✓ PASS: ZaloPay added WITHOUT modifying OrderService!\n");

        // Test 3.4: APPLEPAY Payment - NEW FEATURE
        System.out.println("Test 3.4: APPLEPAY Payment Method [NEW FEATURE]");
        PaymentStrategy applePayPayment = PaymentStrategyFactory.getStrategy("APPLEPAY");
        assert applePayPayment != null : "APPLEPAY payment should exist";
        assert applePayPayment.isSupported("APPLEPAY") : "APPLEPAY should be supported";

        order = service.checkout(cart, user, "APPLEPAY", null);
        assert order.getStatus().equals("SUCCESS") : "Order should be successful";
        System.out.println("✓ PASS: APPLEPAY payment processed");
        System.out.println("✓ PASS: ApplePay added WITHOUT modifying OrderService!\n");

        // Test 3.5: Invalid payment method
        System.out.println("Test 3.5: Invalid payment method");
        try {
            PaymentStrategyFactory.getStrategy("INVALID");
            assert false : "Should throw exception for invalid payment method";
        } catch (RuntimeException e) {
            System.out.println("✓ PASS: Exception thrown for invalid payment method\n");
        }
    }

    // ==================== TEST SUITE 4: Notification Methods ====================
    private static void testNotificationMethods() {
        System.out.println("\n═══ TEST SUITE 4: Notification Methods ═══\n");

        User user = new User("user@example.com", 1);
        Cart cart = new Cart();
        cart.addItem(new Item(100000, 1));

        // Test 4.1: Email Notification (default)
        System.out.println("Test 4.1: Email Notification (Default)");
        NotificationStrategy emailNotif = NotificationStrategyFactory.getStrategy("EMAIL");
        assert emailNotif != null : "EMAIL notification should exist";
        assert emailNotif.isAvailable("EMAIL") : "EMAIL should be available";

        OrderService service = new OrderService("EMAIL");
        Order order = service.checkout(cart, user, "MOMO", null);

        assert order.getStatus().equals("SUCCESS") : "Order should be successful";
        System.out.println("✓ PASS: Email notification sent\n");

        // Test 4.2: SMS Notification
        System.out.println("Test 4.2: SMS Notification");
        NotificationStrategy smsNotif = NotificationStrategyFactory.getStrategy("SMS");
        assert smsNotif != null : "SMS notification should exist";
        assert smsNotif.isAvailable("SMS") : "SMS should be available";

        service = new OrderService("SMS");
        order = service.checkout(cart, user, "VNPAY", null);

        assert order.getStatus().equals("SUCCESS") : "Order should be successful";
        System.out.println("✓ PASS: SMS notification sent\n");

        // Test 4.3: Telegram Notification - NEW FEATURE
        System.out.println("Test 4.3: Telegram Notification [NEW FEATURE]");
        NotificationStrategy telegramNotif = NotificationStrategyFactory.getStrategy("TELEGRAM");
        assert telegramNotif != null : "TELEGRAM notification should exist";
        assert telegramNotif.isAvailable("TELEGRAM") : "TELEGRAM should be available";

        service = new OrderService("TELEGRAM");
        order = service.checkout(cart, user, "MOMO", null);

        assert order.getStatus().equals("SUCCESS") : "Order should be successful";
        System.out.println("✓ PASS: Telegram notification sent");
        System.out.println("✓ PASS: Telegram added WITHOUT modifying OrderService!\n");

        // Test 4.4: Invalid notification type
        System.out.println("Test 4.4: Invalid notification type");
        try {
            NotificationStrategyFactory.getStrategy("INVALID");
            assert false : "Should throw exception for invalid notification type";
        } catch (RuntimeException e) {
            System.out.println("✓ PASS: Exception thrown for invalid notification type\n");
        }
    }

    // ==================== TEST SUITE 5: Advanced Scenarios ====================
    private static void testAdvancedScenarios() {
        System.out.println("\n═══ TEST SUITE 5: Advanced Scenarios ═══\n");

        // Scenario 1: Combination of features
        System.out.println("Scenario 1: VIP Voucher + ZaloPay + SMS Notification");
        Cart cart = new Cart();
        cart.addItem(new Item(100000, 2));  // 200,000
        User user = new User("vip@example.com", 1);

        OrderService service = new OrderService("SMS");
        Order order = service.checkout(cart, user, "ZALOPAY", "VIP2024");

        // 200,000 * 0.8 (VIP discount) = 160,000
        assert order.getTotalAmount() == 160000 : "Final total should be 160,000";
        System.out.println("✓ PASS: 200,000 → 160,000 (VIP discount) with ZaloPay + SMS\n");

        // Scenario 2: Different combinations
        System.out.println("Scenario 2: FreeShip Voucher + APPLEPAY + TELEGRAM");
        cart = new Cart();
        cart.addItem(new Item(100000, 1));  // 100,000

        service = new OrderService("TELEGRAM");
        order = service.checkout(cart, user, "APPLEPAY", "FREESHIP2024");

        // 100,000 - 30,000 (FreeShip) = 70,000
        assert order.getTotalAmount() == 70000 : "Final total should be 70,000";
        System.out.println("✓ PASS: 100,000 → 70,000 (FreeShip) with ApplePay + Telegram\n");

        // Scenario 3: User validation
        System.out.println("Scenario 3: User status validation");
        User lockedUser = new User("locked@example.com", 0);
        cart = new Cart();
        cart.addItem(new Item(100000, 1));

        service = new OrderService();
        try {
            order = service.checkout(cart, lockedUser, "MOMO", null);
            assert false : "Should throw exception for locked user";
        } catch (RuntimeException e) {
            System.out.println("✓ PASS: Exception thrown for locked user: " + e.getMessage() + "\n");
        }

        // Scenario 4: Large order with multiple items
        System.out.println("Scenario 4: Complex order with multiple items and Summer discount");
        cart = new Cart();
        cart.addItem(new Item(50000, 5));   // 250,000
        cart.addItem(new Item(30000, 3));   // 90,000
        cart.addItem(new Item(20000, 2));   // 40,000
        // Total: 380,000

        User newUser = new User("bulk@example.com", 1);

        service = new OrderService("EMAIL");
        order = service.checkout(cart, newUser, "VNPAY", "SUMMER2024");

        // 380,000 * 0.5 (Summer discount) = 190,000
        assert order.getTotalAmount() == 190000 : "Final total should be 190,000";
        System.out.println("✓ PASS: 380,000 → 190,000 (Summer 50% discount) with VNPAY + Email\n");
    }
}

