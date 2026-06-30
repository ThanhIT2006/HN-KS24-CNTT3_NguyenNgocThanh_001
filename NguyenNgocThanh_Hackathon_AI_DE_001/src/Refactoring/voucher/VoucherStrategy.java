package Refactoring.voucher;

/**
 * Strategy interface for voucher discount calculation
 * Allows adding new voucher types without modifying existing code
 */
public interface VoucherStrategy {
    double applyDiscount(double amount);
    boolean isApplicable(String voucherCode);
}

