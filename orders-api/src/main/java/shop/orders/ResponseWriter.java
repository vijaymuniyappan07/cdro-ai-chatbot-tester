package shop.orders;

import java.math.BigDecimal;

final class ResponseWriter {

    private ResponseWriter() {
    }

    static String total(int quantity, BigDecimal total) {
        return "{\"quantity\":" + quantity + ",\"total\":\"" + total.toPlainString() + "\"}";
    }
}
