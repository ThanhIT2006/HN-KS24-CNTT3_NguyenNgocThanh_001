# CLASS DIAGRAM & ARCHITECTURE

## System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        REFACTORED ORDER SERVICE                        │
│                    Following Open/Closed Principle                      │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                                                                         │
│                      OrderService (Core Logic)                          │
│                      ├─ CLOSED for modification                        │
│                      ├─ OPEN for extension                             │
│                      └─ Uses only Interfaces, not Implementations      │
│                                                                         │
└─────────────────┬────────────────────────┬────────────────────┬────────┘
                  │                        │                    │
          ┌───────▼────────┐      ┌────────▼─────────┐  ┌──────▼──────────┐
          │   Voucher      │      │   Payment        │  │  Notification   │
          │   Strategies   │      │   Strategies     │  │  Strategies     │
          └───────┬────────┘      └────────┬─────────┘  └──────┬──────────┘
                  │                        │                   │
        ┌─────────┼─────────┐    ┌─────────┼──────────┐  ┌─────┼──────────┐
        │         │         │    │         │          │  │     │          │
     ┌──▼─┐  ┌───▼──┐  ┌──▼──┐ ┌▼────┐ ┌─▼──┐  ┌──▼──┐ │ ┌───▼──┐  ┌──▼──┐
     │VIP │  │Free  │  │ Sum │ │Momo │ │VN  │  │Zalo │ │ │Email │  │SMS  │
     │    │  │Ship  │  │mer  │ │     │ │Pay │  │Pay  │ │ │      │  │     │
     └────┘  └──────┘  └─────┘ └─────┘ └────┘  └─────┘ │ └──────┘  └─────┘
             (20%)      (50%)   (Momo)  (VN)   (ZaloPay) │
              (-30k)              API     API    API     │
                                                         └─ (Email)
                                                            (SMS)
                                                         
                   NEW: Easy to add without modifying OrderService!
```

---

## Class Diagram (UML)

```
                          ┌──────────────────┐
                          │ OrderService     │
                          │──────────────────│
                          │- notificationSt..│
                          │- paymentStrategy │
                          │- voucherStrategy │
                          │──────────────────│
                          │+ checkout()      │
                          │+ validateUser()  │
                          │+ applyVoucher()  │
                          │+ processPayment()│
                          └────────┬─────────┘
                                   │
                   ┌───────────────┼───────────────┐
                   │               │               │
        ┌──────────▼─────────┐     │       ┌───────▼────────────┐
        │ VoucherStrategy    │     │       │PaymentStrategy     │
        │ <<interface>>      │     │       │<<interface>>       │
        │────────────────────│     │       │───────────────────│
        │+ applyDiscount()   │     │       │+ processPayment()  │
        │+ isApplicable()    │     │       │+ isSupported()     │
        └────────┬───────────┘     │       └─────────┬──────────┘
                 │                 │               │
        ┌────────┼──────────┐      │      ┌────────┼──────────────┐
        │        │          │      │      │        │              │
   ┌────▼────┐┌──▼──────┐ ┌─▼────┐│   ┌──▼───┐┌──▼──┐┌────▼───┐
   │VipVoucher││FreeShip││Summer ││   │Momo  ││VNPay││ZaloPay  │
   │Strategy  ││Voucher ││Voucher││   │Strat.││Strat││Strategy │
   │          ││Strategy││       ││   │      ││     │└────┬───┘
   └──────────┘└────────┘└────┬──┘│   └──────┘└─────┘     │
                         (NEW) │   │         (NEW)        │
                               │   │                      │
                               │   └──────┐               │
                               │    ┌─────▼────────────┐ │
                               │    │Notification      │ │
                               │    │Strategy          │ │
                               │    │<<interface>>     │ │
                               │    │─────────────────│ │
                               │    │+sendNotification│ │
                               │    │+isAvailable()   │ │
                               │    └────────┬────────┘ │
                               │            │          │
                               │  ┌─────────┼──────┐   │
                               │  │         │      │   │
                               │ ┌▼──────┐┌─▼───┐┌┴┐  │
                               │ │Email  ││SMS  ││Tg│ │
                               │ │Notif..││Notif││nm│ │
                               │ │       ││     ││l │ │
                               │ └───────┘└─────┘└──┘ │
                               │         (NEW)        │
                               └──────────────────────┘
```

---

## Factory Pattern Classes

```
┌──────────────────────────────────────────┐
│    VoucherStrategyFactory                │
│  <<Singleton/Static Registry>>           │
├──────────────────────────────────────────┤
│ - strategies: List<VoucherStrategy>      │
├──────────────────────────────────────────┤
│ + registerStrategy(VoucherStrategy)      │
│ + getStrategy(String code)               │
└──────────────────────────────────────────┘
         │
         │ creates/retrieves
         │
         ▼
    VoucherStrategy
    (Interface)

┌──────────────────────────────────────────┐
│    PaymentStrategyFactory                │
│  <<Singleton/Static Registry>>           │
├──────────────────────────────────────────┤
│ - strategies: Map<String, PaymentStrat.>│
├──────────────────────────────────────────┤
│ + registerStrategy(PaymentStrategy)      │
│ + getStrategy(String method)             │
└──────────────────────────────────────────┘
         │
         │ creates/retrieves
         │
         ▼
    PaymentStrategy
    (Interface)

┌──────────────────────────────────────────┐
│    NotificationStrategyFactory           │
│  <<Singleton/Static Registry>>           │
├──────────────────────────────────────────┤
│ - strategies: Map<String, Notif.Strat.> │
├──────────────────────────────────────────┤
│ + registerStrategy(NotificationStrategy) │
│ + getStrategy(String type)               │
└──────────────────────────────────────────┘
         │
         │ creates/retrieves
         │
         ▼
    NotificationStrategy
    (Interface)
```

---

## Dependency Flow

### BEFORE Refactoring (Problem)
```
Client Code
    │
    └──► OrderService
            │
            ├──► Hard-coded Voucher logic (if-else)
            │
            ├──► Hard-coded Payment logic (if-else)
            │
            └──► Hard-coded Notification logic
            
    ❌ Tightly coupled
    ❌ Hard to extend
    ❌ Hard to test
```

### AFTER Refactoring (Solution)
```
Client Code
    │
    └──► OrderService (Core Logic)
            │
            ├──► VoucherStrategyFactory ──► VoucherStrategy (Interface)
            │                                  ├── VipVoucherStrategy
            │                                  ├── FreeShipVoucherStrategy
            │                                  └── SummerVoucherStrategy (NEW)
            │
            ├──► PaymentStrategyFactory ──► PaymentStrategy (Interface)
            │                                  ├── MomoPaymentStrategy
            │                                  ├── VnpayPaymentStrategy
            │                                  ├── ZaloPayPaymentStrategy (NEW)
            │                                  └── ApplePayPaymentStrategy (NEW)
            │
            └──► NotificationStrategyFactory ──► NotificationStrategy (Interface)
                                                   ├── EmailNotificationStrategy
                                                   ├── SmsNotificationStrategy
                                                   └── TelegramNotificationStrategy (NEW)
    
    ✅ Loosely coupled
    ✅ Easy to extend
    ✅ Easy to test
    ✅ Open/Closed Principle
```

---

## Sequence Diagram: Checkout Process

```
Client          OrderService      Factory         Strategy
  │                 │               │                │
  ├─checkout()─────►│               │                │
  │                 │               │                │
  │                 ├─validateUser()                 │
  │                 │               │                │
  │                 ├─calculateSubtotal()            │
  │                 │               │                │
  │                 ├─applyVoucher()│                │
  │                 │               │                │
  │                 ├─────getStrategy(voucherCode)──►│
  │                 │◄──────return VoucherStrategy───┤
  │                 │               │                │
  │                 │                              applyDiscount()
  │                 │◄─────────return discounted amount
  │                 │               │                │
  │                 ├─processPayment()               │
  │                 │               │                │
  │                 ├─────getStrategy(paymentMethod)►│
  │                 │◄──────return PaymentStrategy───┤
  │                 │               │                │
  │                 │                              processPayment()
  │                 │◄─────────return void───────────┤
  │                 │               │                │
  │                 ├─sendOrderNotification()        │
  │                 │               │                │
  │                 ├─────getStrategy(notificationType)
  │                 │◄──────return NotificationStrategy
  │                 │               │                │
  │                 │                              sendNotification()
  │                 │◄─────────return void───────────┤
  │                 │               │                │
  │◄────Order───────┤               │                │
```

---

## File Structure

```
src/Refactoring/
│
├── OrderService.java ⭐
│   └─ Core checkout logic (UNCHANGED in extension scenarios)
│
├── Cart.java
├── Item.java
├── User.java
├── Order.java
├── OrderServiceExample.java
├── OrderServiceTest.java
│
├── voucher/
│   ├── VoucherStrategy.java (Interface)
│   ├── VipVoucherStrategy.java
│   ├── FreeShipVoucherStrategy.java
│   └── SummerVoucherStrategy.java ◀── NEW FEATURE EXAMPLE
│
├── payment/
│   ├── PaymentStrategy.java (Interface)
│   ├── MomoPaymentStrategy.java
│   ├── VnpayPaymentStrategy.java
│   ├── ZaloPayPaymentStrategy.java ◀── NEW FEATURE EXAMPLE
│   └── ApplePayPaymentStrategy.java ◀── NEW FEATURE EXAMPLE
│
├── notification/
│   ├── NotificationStrategy.java (Interface)
│   ├── EmailNotificationStrategy.java
│   ├── SmsNotificationStrategy.java
│   └── TelegramNotificationStrategy.java ◀── NEW FEATURE EXAMPLE
│
└── factory/
    ├── VoucherStrategyFactory.java
    ├── PaymentStrategyFactory.java
    └── NotificationStrategyFactory.java
```

---

## Design Patterns Used

### 1. Strategy Pattern
**Purpose:** Define a family of algorithms, encapsulate each one, and make them interchangeable.

**Implementation:**
- Interface: VoucherStrategy, PaymentStrategy, NotificationStrategy
- Concrete: VipVoucherStrategy, MomoPaymentStrategy, etc.
- Client: OrderService

**Benefits:**
- Runtime algorithm selection
- Easy to add new algorithms
- Testing individual algorithms

### 2. Factory Pattern
**Purpose:** Create objects without specifying their exact classes.

**Implementation:**
- VoucherStrategyFactory.getStrategy(code)
- PaymentStrategyFactory.getStrategy(method)
- NotificationStrategyFactory.getStrategy(type)

**Benefits:**
- Centralized object creation
- Easy registration of new types
- Consistent interface

### 3. Registry Pattern
**Purpose:** Maintain a registry of available implementations.

**Implementation:**
- Static maps/lists in Factory classes
- registerStrategy() methods
- Runtime registration

---

## Key Metrics

| Aspect | Before | After |
|--------|--------|-------|
| OrderService complexity | 22 lines | 94 lines (but cleaner) |
| Lines per concern | Mixed | Separated |
| Adding new feature | Modify OrderService | Add new class only |
| Risk of regression | **HIGH** | **ZERO** |
| Code duplication | Some | None |
| Testability | Hard | Easy |
| Reusability | Limited | High |

---

## Extension Points

```
To extend the system, you only need to:

1. Voucher Extension:
   ✓ Implement VoucherStrategy
   ✓ Register in VoucherStrategyFactory
   ✓ Done! (OrderService unchanged)

2. Payment Extension:
   ✓ Implement PaymentStrategy
   ✓ Register in PaymentStrategyFactory
   ✓ Done! (OrderService unchanged)

3. Notification Extension:
   ✓ Implement NotificationStrategy
   ✓ Register in NotificationStrategyFactory
   ✓ Done! (OrderService unchanged)
```

---

## SOLID Principles Visualization

```
┌────────────────────────────────────────────────────────────┐
│                    SOLID Principles                        │
├────────────────────────────────────────────────────────────┤
│                                                            │
│  S - Single Responsibility Principle                       │
│      ├─ OrderService: Orchestrate checkout               │
│      ├─ VipVoucherStrategy: Apply VIP discount           │
│      └─ MomoPaymentStrategy: Process Momo payment        │
│                                                            │
│  O - Open/Closed Principle                                │
│      ├─ OPEN for extension: Add new strategies           │
│      └─ CLOSED for modification: Core unchanged          │
│                                                            │
│  L - Liskov Substitution Principle                         │
│      ├─ PaymentStrategy implementations interchangeable  │
│      └─ VoucherStrategy implementations interchangeable  │
│                                                            │
│  I - Interface Segregation Principle                       │
│      ├─ VoucherStrategy: 2 methods (focused)             │
│      ├─ PaymentStrategy: 2 methods (focused)             │
│      └─ NotificationStrategy: 2 methods (focused)        │
│                                                            │
│  D - Dependency Inversion Principle                        │
│      └─ OrderService depends on abstractions not on      │
│         concrete implementations                          │
│                                                            │
└────────────────────────────────────────────────────────────┘
```

---

## Summary

✅ **Clean Architecture**
✅ **Design Patterns Applied**
✅ **SOLID Principles Followed**
✅ **Easy to Extend**
✅ **Easy to Test**
✅ **Professional Code Quality**
✅ **Enterprise-Ready Solution**

