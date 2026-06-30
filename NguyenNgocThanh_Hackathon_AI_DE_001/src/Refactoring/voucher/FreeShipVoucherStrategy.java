package Refactoring.voucher;

/**
 * Concrete implementation for Free Shipping voucher
 * Deducts 30000 from total amount
 */
public class FreeShipVoucherStrategy implements VoucherStrategy {
    
    @Override
    public double applyDiscount(double amount) {
        return amount - 30000; // Fixed discount
    }
    
    @Override
    public boolean isApplicable(String voucherCode) {
        return voucherCode != null && voucherCode.startsWith("FREESHIP");
    }
}

