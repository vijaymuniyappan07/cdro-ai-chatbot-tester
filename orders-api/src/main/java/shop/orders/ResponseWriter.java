package shop.orders;

import java.math.BigDecimal;

final class ResponseWriter {

    private ResponseWriter() {
    }

    static String total(int quantity, BigDecimal total, String currency) {
        return "{\"quantity\":" + quantity + ",\"total\":\"" + total.toPlainString()
                + "\",\"currency\":\"" + currency + "\"}";
    }
}
