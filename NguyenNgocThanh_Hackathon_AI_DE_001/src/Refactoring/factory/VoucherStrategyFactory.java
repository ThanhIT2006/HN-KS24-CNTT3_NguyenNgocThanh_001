package Refactoring.factory;

import Refactoring.voucher.*;
import java.util.*;

/**
 * Factory class for creating voucher strategy instances
 * Centralizes voucher type registration
 */
public class VoucherStrategyFactory {
    private static final List<VoucherStrategy> strategies = new ArrayList<>();
    
    static {
        // Register all available voucher types
        registerStrategy(new VipVoucherStrategy());
        registerStrategy(new FreeShipVoucherStrategy());
        // NEW voucher types can be registered here without modifying OrderService
    }
    
    public static void registerStrategy(VoucherStrategy strategy) {
        strategies.add(strategy);
    }
    
    public static VoucherStrategy getStrategy(String voucherCode) {
        for (VoucherStrategy strategy : strategies) {
            if (strategy.isApplicable(voucherCode)) {
                return strategy;
            }
        }
        return null; // No applicable voucher
    }
}

