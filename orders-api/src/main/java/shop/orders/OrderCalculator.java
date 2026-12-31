package shop.orders;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class OrderCalculator {

    private static final int BULK_QUANTITY = 10;
    private static final BigDecimal BULK_RATE = new BigDecimal("0.90");

    /** Orders of ten or more items get 10% off. */
    public BigDecimal total(int quantity, BigDecimal unitPrice) {
        if (quantity < 0 || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("quantity and price must not be negative");
        }
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));
        if (quantity >= BULK_QUANTITY) {
            total = total.multiply(BULK_RATE);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
