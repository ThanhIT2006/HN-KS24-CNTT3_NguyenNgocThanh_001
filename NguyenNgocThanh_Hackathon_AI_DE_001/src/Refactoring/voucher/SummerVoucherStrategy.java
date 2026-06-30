package Refactoring.voucher;

/**
 * EXAMPLE: How to add a new voucher type (e.g., SUMMER discount)
 * 
 * To add this new voucher, we ONLY need to:
 * 1. Create this new class (no modification to existing code)
 * 2. Register it in VoucherStrategyFactory
 * 
 * The core OrderService logic remains UNCHANGED
 */
public class SummerVoucherStrategy implements VoucherStrategy {
    
    @Override
    public double applyDiscount(double amount) {
        return amount * 0.5; // 50% discount
    }
    
    @Override
    public boolean isApplicable(String voucherCode) {
        return voucherCode != null && voucherCode.startsWith("SUMMER");
    }
}

