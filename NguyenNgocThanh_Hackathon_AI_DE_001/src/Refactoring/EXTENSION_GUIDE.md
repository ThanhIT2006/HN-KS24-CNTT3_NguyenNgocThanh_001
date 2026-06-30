# HƯỚNG DẪN MỞ RỘNG HỆ THỐNG (Extension Guide)

## 1. Thêm Voucher Mới

### Template

```java
package Refactoring.voucher;

public class [VoucherName]VoucherStrategy implements VoucherStrategy {
    
    @Override
    public double applyDiscount(double amount) {
        // Implement your discount logic here
        return amount; // Example: return amount * 0.9 for 10% discount
    }
    
    @Override
    public boolean isApplicable(String voucherCode) {
        return voucherCode != null && voucherCode.startsWith("[VOUCHER_CODE]");
    }
}
```

### Ví Dụ: Thêm "LOYALTY" Voucher (5% discount cho khách hàng trung thành)

```java
package Refactoring.voucher;

public class LoyaltyVoucherStrategy implements VoucherStrategy {
    
    @Override
    public double applyDiscount(double amount) {
        return amount * 0.95; // 5% discount
    }
    
    @Override
    public boolean isApplicable(String voucherCode) {
        return voucherCode != null && voucherCode.startsWith("LOYALTY");
    }
}
```

### Registration

Thêm dòng này vào `VoucherStrategyFactory.java` static block:

```java
static {
    registerStrategy(new VipVoucherStrategy());
    registerStrategy(new FreeShipVoucherStrategy());
    registerStrategy(new LoyaltyVoucherStrategy()); // ← NEW
}
```

### Sử Dụng

```java
Order order = service.checkout(cart, user, "MOMO", "LOYALTY2024");
```

---

## 2. Thêm Payment Method Mới

### Template

```java
package Refactoring.payment;

public class [PaymentName]PaymentStrategy implements PaymentStrategy {
    
    @Override
    public void processPayment(double amount, String userEmail) {
        // Implement your payment processing logic here
        System.out.println("Processing payment of " + amount + " via [PaymentName]");
    }
    
    @Override
    public boolean isSupported(String paymentMethod) {
        return "[PAYMENT_CODE]".equals(paymentMethod);
    }
}
```

### Ví Dụ: Thêm "BANK" Payment Method (Chuyển khoản ngân hàng)

```java
package Refactoring.payment;

public class BankTransferPaymentStrategy implements PaymentStrategy {
    
    @Override
    public void processPayment(double amount, String userEmail) {
        System.out.println("Connecting to Bank Transfer API...");
        System.out.println("Processing bank transfer of " + amount);
        System.out.println("Reference: ORD-" + System.currentTimeMillis());
    }
    
    @Override
    public boolean isSupported(String paymentMethod) {
        return "BANK".equals(paymentMethod);
    }
}
```

### Registration

Thêm dòng này vào `PaymentStrategyFactory.java` static block:

```java
static {
    registerStrategy(new MomoPaymentStrategy());
    registerStrategy(new VnpayPaymentStrategy());
    registerStrategy(new ZaloPayPaymentStrategy());
    registerStrategy(new BankTransferPaymentStrategy()); // ← NEW
}
```

### Sử Dụng

```java
Order order = service.checkout(cart, user, "BANK", "VIP2024");
```

---

## 3. Thêm Notification Method Mới

### Template

```java
package Refactoring.notification;

public class [NotificationName]NotificationStrategy implements NotificationStrategy {
    
    @Override
    public void sendNotification(String recipient, String message) {
        // Implement your notification logic here
        System.out.println("Sending notification to " + recipient + ": " + message);
    }
    
    @Override
    public boolean isAvailable(String notificationType) {
        return "[NOTIFICATION_CODE]".equals(notificationType);
    }
}
```

### Ví Dụ: Thêm "PUSH" Notification (Push notification qua app)

```java
package Refactoring.notification;

public class PushNotificationStrategy implements NotificationStrategy {
    
    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("Sending push notification to " + recipient);
        System.out.println("Message: " + message);
        System.out.println("Delivered via: App Push Notification");
    }
    
    @Override
    public boolean isAvailable(String notificationType) {
        return "PUSH".equals(notificationType);
    }
}
```

### Registration

Thêm dòng này vào `NotificationStrategyFactory.java` static block:

```java
static {
    registerStrategy("EMAIL", new EmailNotificationStrategy());
    registerStrategy("SMS", new SmsNotificationStrategy());
    registerStrategy("PUSH", new PushNotificationStrategy()); // ← NEW
}
```

### Sử Dụng

```java
OrderService service = new OrderService("PUSH");
Order order = service.checkout(cart, user, "MOMO", "VIP2024");
```

---

## 4. Advanced: Conditional Voucher (Điều kiện áp dụng)

### Ví Dụ: "STUDENT" Voucher (5% discount, chỉ áp dụng cho orders >= 500,000)

```java
package Refactoring.voucher;

public class StudentVoucherStrategy implements VoucherStrategy {
    private static final double MINIMUM_AMOUNT = 500000;
    private static final double DISCOUNT_RATE = 0.95; // 5% discount
    
    @Override
    public double applyDiscount(double amount) {
        if (amount >= MINIMUM_AMOUNT) {
            return amount * DISCOUNT_RATE;
        }
        return amount; // Không áp dụng discount nếu không đủ điều kiện
    }
    
    @Override
    public boolean isApplicable(String voucherCode) {
        return voucherCode != null && voucherCode.startsWith("STUDENT");
    }
}
```

---

## 5. Advanced: Payment Method with Authentication

### Ví Dụ: "CREDITCARD" Payment Method (Có xác thực)

```java
package Refactoring.payment;

public class CreditCardPaymentStrategy implements PaymentStrategy {
    
    @Override
    public void processPayment(double amount, String userEmail) {
        System.out.println("Connecting to Credit Card API...");
        System.out.println("Authenticating payment gateway...");
        System.out.println("Processing payment of " + amount + " via Credit Card");
        System.out.println("3D Secure verification initiated");
    }
    
    @Override
    public boolean isSupported(String paymentMethod) {
        return "CREDITCARD".equals(paymentMethod);
    }
}
```

---

## 6. Advanced: Multi-Channel Notification

### Ví Dụ: "MULTI" Notification (Gửi qua Email + SMS)

```java
package Refactoring.notification;

public class MultiChannelNotificationStrategy implements NotificationStrategy {
    private EmailNotificationStrategy emailStrategy = new EmailNotificationStrategy();
    private SmsNotificationStrategy smsStrategy = new SmsNotificationStrategy();
    
    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("=== MULTI-CHANNEL NOTIFICATION ===");
        emailStrategy.sendNotification(recipient, message);
        smsStrategy.sendNotification(recipient, message);
    }
    
    @Override
    public boolean isAvailable(String notificationType) {
        return "MULTI".equals(notificationType);
    }
}
```

---

## 7. Checklist Khi Thêm Tính Năng Mới

### ✅ Thêm Voucher

- [ ] Tạo class mới implements `VoucherStrategy`
- [ ] Implement `applyDiscount()` method
- [ ] Implement `isApplicable()` method (check voucher code)
- [ ] Register trong `VoucherStrategyFactory.java`
- [ ] Test với `OrderService.checkout()`

### ✅ Thêm Payment Method

- [ ] Tạo class mới implements `PaymentStrategy`
- [ ] Implement `processPayment()` method
- [ ] Implement `isSupported()` method (check payment method)
- [ ] Register trong `PaymentStrategyFactory.java`
- [ ] Test với `OrderService.checkout()`

### ✅ Thêm Notification Method

- [ ] Tạo class mới implements `NotificationStrategy`
- [ ] Implement `sendNotification()` method
- [ ] Implement `isAvailable()` method (check notification type)
- [ ] Register trong `NotificationStrategyFactory.java`
- [ ] Test với `OrderService` constructor

---

## 8. Troubleshooting

### ❌ "Payment method not supported"

**Nguyên nhân:** Payment Method không được register

**Giải pháp:** Thêm `registerStrategy()` vào `PaymentStrategyFactory.java`

### ❌ "Notification type not supported"

**Nguyên nhân:** Notification Type không được register

**Giải pháp:** Thêm `registerStrategy()` vào `NotificationStrategyFactory.java`

### ❌ Voucher không áp dụng

**Nguyên nhân:** `isApplicable()` trả về false

**Giải pháp:** Kiểm tra logic trong `isApplicable()` hoặc voucher code không match

---

## 9. Best Practices

✅ **DO:**
- Tạo class riêng cho mỗi strategy
- Implement interface đầy đủ
- Thêm JavaDoc comments
- Register strategy ngay trong Factory
- Unit test mỗi strategy riêng lẻ

❌ **DON'T:**
- Không sửa `OrderService.java` để thêm tính năng mới
- Không hard-code logic vào OrderService
- Không quên register strategy
- Không implement interface không đầy đủ

---

## 10. Ví Dụ Hoàn Chỉnh: Thêm "PAYPAL" Payment Method

### File: `PayPalPaymentStrategy.java`

```java
package Refactoring.payment;

public class PayPalPaymentStrategy implements PaymentStrategy {
    
    @Override
    public void processPayment(double amount, String userEmail) {
        System.out.println("=== PayPal Payment Processing ===");
        System.out.println("Connecting to PayPal API...");
        System.out.println("User Email: " + userEmail);
        System.out.println("Amount: " + amount);
        System.out.println("Redirecting to PayPal..."); 
        System.out.println("Payment completed successfully");
    }
    
    @Override
    public boolean isSupported(String paymentMethod) {
        return "PAYPAL".equals(paymentMethod);
    }
}
```

### Sửa: `PaymentStrategyFactory.java`

```java
static {
    registerStrategy(new MomoPaymentStrategy());
    registerStrategy(new VnpayPaymentStrategy());
    registerStrategy(new ZaloPayPaymentStrategy());
    registerStrategy(new PayPalPaymentStrategy()); // ← NEW
}
```

### Sử dụng

```java
OrderService service = new OrderService();
Order order = service.checkout(cart, user, "PAYPAL", "VIP2024");
```

---

**Kết luận:** Với cấu trúc này, bạn có thể thêm bao nhiêu tính năng mới tùy ý mà không cần sửa `OrderService.java` - Đó chính là Open/Closed Principle! 🎉

