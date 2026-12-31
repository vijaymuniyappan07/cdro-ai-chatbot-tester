package shop.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OrderCalculatorTest {

    private final OrderCalculator calculator = new OrderCalculator();

    @Test
    void smallOrderPaysFullPrice() {
        assertEquals(new BigDecimal("45.00"), calculator.total(9, new BigDecimal("5.00")));
    }

    @Test
    void tenItemsGetTheBulkDiscount() {
        assertEquals(new BigDecimal("45.00"), calculator.total(10, new BigDecimal("5.00")));
    }

    @Test
    void negativeQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> calculator.total(-1, BigDecimal.ONE));
    }
}
