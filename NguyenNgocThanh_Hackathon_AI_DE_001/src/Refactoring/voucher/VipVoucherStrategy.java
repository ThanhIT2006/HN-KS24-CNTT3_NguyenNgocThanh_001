package Refactoring.voucher;

/**
 * Concrete implementation for VIP voucher
 * Provides 20% discount
 */
public class VipVoucherStrategy implements VoucherStrategy {
    
    @Override
    public double applyDiscount(double amount) {
        return amount * 0.8; // 20% discount
    }
    
    @Override
    public boolean isApplicable(String voucherCode) {
        return voucherCode != null && voucherCode.startsWith("VIP");
    }
}

