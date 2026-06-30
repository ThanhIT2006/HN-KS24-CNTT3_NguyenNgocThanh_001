package Refactoring.factory;

import Refactoring.payment.*;
import java.util.*;

/**
 * Factory class for creating payment strategy instances
 * Centralizes payment method registration
 */
public class PaymentStrategyFactory {
    private static final Map<String, PaymentStrategy> strategies = new HashMap<>();
    
    static {
        // Register all available payment methods
        registerStrategy(new MomoPaymentStrategy());
        registerStrategy(new VnpayPaymentStrategy());
        registerStrategy(new ZaloPayPaymentStrategy());
        // NEW payment methods can be registered here without modifying OrderService
    }
    
    public static void registerStrategy(PaymentStrategy strategy) {
        strategies.put(strategy.getClass().getSimpleName(), strategy);
    }
    
    public static PaymentStrategy getStrategy(String paymentMethod) {
        for (PaymentStrategy strategy : strategies.values()) {
            if (strategy.isSupported(paymentMethod)) {
                return strategy;
            }
        }
        throw new RuntimeException("Payment method not supported: " + paymentMethod);
    }
}

