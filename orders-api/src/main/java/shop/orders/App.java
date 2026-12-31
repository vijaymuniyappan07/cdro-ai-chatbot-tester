package shop.orders;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class App {

    private static final OrderCalculator CALCULATOR = new OrderCalculator();

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", exchange -> send(exchange, 200, "{\"status\":\"ok\"}"));
        server.createContext("/orders/total", App::total);
        server.start();
        System.out.println("orders-api listening on " + port);
    }

    private static void total(HttpExchange exchange) throws IOException {
        try {
            Map<String, String> query = parse(exchange.getRequestURI().getQuery());
            int quantity = Integer.parseInt(query.getOrDefault("qty", ""));
            BigDecimal price = new BigDecimal(query.getOrDefault("price", ""));
            send(exchange, 200, ResponseWriter.total(quantity, CALCULATOR.total(quantity, price)));
        } catch (IllegalArgumentException e) {
            send(exchange, 400, "{\"message\":\"qty and price must be non-negative numbers\"}");
        }
    }

    private static Map<String, String> parse(String query) {
        Map<String, String> values = new HashMap<>();
        if (query != null) {
            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);
                if (parts.length == 2) {
                    values.put(parts[0], parts[1]);
                }
            }
        }
        return values;
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
