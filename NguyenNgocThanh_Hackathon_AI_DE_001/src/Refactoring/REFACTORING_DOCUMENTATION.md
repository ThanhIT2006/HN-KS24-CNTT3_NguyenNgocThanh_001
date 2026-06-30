# REFACTORING DOCUMENTATION: Open/Closed Principle

## Vấn Đề Ban Đầu (Original Problem)

Đoạn mã gốc vi phạm **Open/Closed Principle** vì:

```java
public class OrderService {
    public Order checkout(Cart cart, User user, String paymentMethod, String voucherCode) {
        // ...
        // Xử lý Voucher: cần if-else cho mỗi loại
        if (voucherCode.startsWith("VIP")) total = total * 0.8;
        else if (voucherCode.startsWith("FREESHIP")) total = total - 30000;
        
        // Xử lý Payment: cần if-else cho mỗi phương thức
        if (paymentMethod.equals("MOMO")) { ... }
        else if (paymentMethod.equals("VNPAY")) { ... }
        
        // Thông báo: hard-coded Email
        System.out.println("Sending email to...");
    }
}
```

### Hậu Quả:
- **Mỗi lần thêm Voucher mới** → Phải sửa `checkout()`
- **Mỗi lần thêm Payment Method mới** → Phải sửa `checkout()`
- **Mỗi lần thêm Notification Method mới** → Phải sửa `checkout()`
- Rủi ro làm hỏng logic cũ → Bug khó tìm
- Không tuân thủ Single Responsibility Principle

## Giải Pháp: Strategy Pattern + Factory Pattern

### 1️⃣ VOUCHER: VoucherStrategy Interface

```
VoucherStrategy (Interface)
├── VipVoucherStrategy (20% discount)
├── FreeShipVoucherStrategy (Fixed -30,000)
├── SummerVoucherStrategy (50% discount) ← NEW - NO modification needed!
└── ...
```

**Lợi ích:**
- Mỗi Voucher là một class riêng
- Thêm Voucher mới = Tạo class mới + Register vào Factory
- `OrderService.checkout()` không cần thay đổi

---

### 2️⃣ PAYMENT: PaymentStrategy Interface

```
PaymentStrategy (Interface)
├── MomoPaymentStrategy
├── VnpayPaymentStrategy
├── ZaloPayPaymentStrategy ← NEW - NO modification needed!
├── ApplePayPaymentStrategy ← NEW - NO modification needed!
└── ...
```

**Lợi ích:**
- Mỗi Payment Method là một class riêng
- Thêm Payment Method mới = Tạo class mới + Register vào Factory
- `OrderService.checkout()` không cần thay đổi

---

### 3️⃣ NOTIFICATION: NotificationStrategy Interface

```
NotificationStrategy (Interface)
├── EmailNotificationStrategy
├── SmsNotificationStrategy
├── TelegramNotificationStrategy ← NEW - NO modification needed!
└── ...
```

**Lợi ích:**
- Mỗi Notification Method là một class riêng
- Thêm Notification Method mới = Tạo class mới + Register vào Factory
- `OrderService.checkout()` không cần thay đổi

---

## Cấu Trúc Dự Án

```
src/Refactoring/
├── OrderService.java (Core logic - CLOSED for modification)
│
├── voucher/
│   ├── VoucherStrategy.java (Interface)
│   ├── VipVoucherStrategy.java
│   ├── FreeShipVoucherStrategy.java
│   └── SummerVoucherStrategy.java (Example of new feature)
│
├── payment/
│   ├── PaymentStrategy.java (Interface)
│   ├── MomoPaymentStrategy.java
│   ├── VnpayPaymentStrategy.java
│   ├── ZaloPayPaymentStrategy.java
│   └── ApplePayPaymentStrategy.java (Example of new feature)
│
├── notification/
│   ├── NotificationStrategy.java (Interface)
│   ├── EmailNotificationStrategy.java
│   ├── SmsNotificationStrategy.java
│   └── TelegramNotificationStrategy.java (Example of new feature)
│
└── factory/
    ├── VoucherStrategyFactory.java (Registry for Vouchers)
    ├── PaymentStrategyFactory.java (Registry for Payments)
    └── NotificationStrategyFactory.java (Registry for Notifications)
```

---

## Cách Sử Dụng

### Sử Dụng Cơ Bản

```java
// Tạo cart và user
Cart cart = new Cart();
cart.addItem(new Item(100000, 2));
User user = new User("customer@email.com", 1);

// Checkout với Email notification (mặc định)
OrderService service = new OrderService();
Order order = service.checkout(cart, user, "MOMO", "VIP2024");
```

### Thay Đổi Notification Method

```java
// Checkout với SMS notification
OrderService service = new OrderService("SMS");
Order order = service.checkout(cart, user, "VNPAY", "FREESHIP");
```

---

## Cách Thêm Tính Năng Mới

### ✅ Thêm Voucher Mới: "BLACKFRIDAY" (30% discount)

**Step 1:** Tạo class `BlackFridayVoucherStrategy.java`

```java
package Refactoring.voucher;

public class BlackFridayVoucherStrategy implements VoucherStrategy {
    @Override
    public double applyDiscount(double amount) {
        return amount * 0.7; // 30% discount
    }
    
    @Override
    public boolean isApplicable(String voucherCode) {
        return voucherCode != null && voucherCode.startsWith("BLACKFRIDAY");
    }
}
```

**Step 2:** Register trong `VoucherStrategyFactory.java`

```java
static {
    registerStrategy(new VipVoucherStrategy());
    registerStrategy(new FreeShipVoucherStrategy());
    registerStrategy(new BlackFridayVoucherStrategy()); // ← Add this line
}
```

**Step 3:** Sử dụng

```java
Order order = service.checkout(cart, user, "MOMO", "BLACKFRIDAY2024");
// ✅ OrderService.java KHÔNG CẦN SỬA ĐỔI!
```

---

### ✅ Thêm Payment Method Mới: "APPLEPAY"

**Step 1:** Tạo class `ApplePayPaymentStrategy.java`

```java
package Refactoring.payment;

public class ApplePayPaymentStrategy implements PaymentStrategy {
    @Override
    public void processPayment(double amount, String userEmail) {
        System.out.println("Connecting to Apple Pay API...");
    }
    
    @Override
    public boolean isSupported(String paymentMethod) {
        return "APPLEPAY".equals(paymentMethod);
    }
}
```

**Step 2:** Register trong `PaymentStrategyFactory.java`

```java
static {
    registerStrategy(new MomoPaymentStrategy());
    registerStrategy(new VnpayPaymentStrategy());
    registerStrategy(new ApplePayPaymentStrategy()); // ← Add this line
}
```

**Step 3:** Sử dụng

```java
Order order = service.checkout(cart, user, "APPLEPAY", "VIP2024");
// ✅ OrderService.java KHÔNG CẦN SỬA ĐỔI!
```

---

### ✅ Thêm Notification Method Mới: "TELEGRAM"

**Step 1:** Tạo class `TelegramNotificationStrategy.java`

```java
package Refactoring.notification;

public class TelegramNotificationStrategy implements NotificationStrategy {
    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("Sending Telegram message to " + recipient);
    }
    
    @Override
    public boolean isAvailable(String notificationType) {
        return "TELEGRAM".equals(notificationType);
    }
}
```

**Step 2:** Register trong `NotificationStrategyFactory.java`

```java
static {
    registerStrategy("EMAIL", new EmailNotificationStrategy());
    registerStrategy("SMS", new SmsNotificationStrategy());
    registerStrategy("TELEGRAM", new TelegramNotificationStrategy()); // ← Add this line
}
```

**Step 3:** Sử dụng

```java
OrderService service = new OrderService("TELEGRAM");
Order order = service.checkout(cart, user, "MOMO", "VIP2024");
// ✅ OrderService.java KHÔNG CẦN SỬA ĐỔI!
```

---

## Design Patterns Sử Dụng

### 1. Strategy Pattern
- **Mục đích:** Định nghĩa một họ các thuật toán, đóng gói mỗi thuật toán, làm cho chúng có thể hoán đổi
- **Áp dụng:** VoucherStrategy, PaymentStrategy, NotificationStrategy
- **Lợi ích:** Dễ dàng thêm/sửa/xóa hành vi mà không ảnh hưởng đến client code

### 2. Factory Pattern
- **Mục đích:** Tạo các object mà không cần chỉ định lớp cụ thể của chúng
- **Áp dụng:** VoucherStrategyFactory, PaymentStrategyFactory, NotificationStrategyFactory
- **Lợi ích:** Tập trung logic tạo object, dễ quản lý registry

---

## So Sánh Trước/Sau

| Yêu Cầu | Trước (OCP Violation) | Sau (OCP Compliant) |
|---------|----------------------|---------------------|
| Thêm Voucher mới | Sửa `OrderService` | Tạo class mới + Register |
| Thêm Payment Method | Sửa `OrderService` | Tạo class mới + Register |
| Thêm Notification | Sửa `OrderService` | Tạo class mới + Register |
| Độ phức tạp | Càng thêm tính năng càng phức tạp | Độ phức tạp không tăng |
| Rủi ro bug | **CAO** - Modify core logic | **THẤP** - Extension only |
| Maintainability | Kém | Tốt |
| Testability | Khó | Dễ |

---

## SOLID Principles Tuân Thủ

✅ **Single Responsibility Principle (SRP)**
- `OrderService`: Chỉ điều phối quá trình checkout
- `VipVoucherStrategy`: Chỉ tính discount VIP
- `MomoPaymentStrategy`: Chỉ xử lý Momo payment

✅ **Open/Closed Principle (OCP)**
- Open for extension: Thêm Strategy mới không cần modify class cũ
- Closed for modification: OrderService không thay đổi

✅ **Liskov Substitution Principle (LSP)**
- Mọi PaymentStrategy có thể thay thế lẫn nhau
- Mọi VoucherStrategy có thể thay thế lẫn nhau

✅ **Interface Segregation Principle (ISP)**
- Interface nhỏ, tập trung: VoucherStrategy chỉ có 2 methods
- Không bắt buộc implement không cần thiết

✅ **Dependency Inversion Principle (DIP)**
- OrderService phụ thuộc vào abstraction (Interface), không phụ thuộc vào implementation

---

## Testing

### Unit Test Example

```java
@Test
public void testVipVoucher() {
    VoucherStrategy strategy = VoucherStrategyFactory.getStrategy("VIP2024");
    double discounted = strategy.applyDiscount(100000);
    assertEquals(80000, discounted);
}

@Test
public void testNewPaymentMethod() {
    PaymentStrategy strategy = PaymentStrategyFactory.getStrategy("ZALOPAY");
    assertNotNull(strategy);
    assertTrue(strategy.isSupported("ZALOPAY"));
}
```

---

## Tóm Tắt

✅ **Mã nguồn mới:**
- ✓ Tuân thủ Open/Closed Principle
- ✓ Dễ mở rộng (thêm voucher, payment, notification mới)
- ✓ Không cần sửa core logic
- ✓ Dễ test và maintain
- ✓ Rủi ro hỏng logic cũ = 0

