package com.src.Controller.Filter;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

// Cho phép FE chạy ở domain khác (vd http://localhost:4200) gọi API.
// Chỉ các origin khai báo trong cors.allowed-origins mới được trả header CORS
public class CorsFilter extends Filter {

    private static final String ALLOWED_METHODS = "GET, POST, PUT, DELETE, OPTIONS";
    // Authorization: token, Content-Type: JSON/file, X-File-Name: tên file khi upload
    private static final String ALLOWED_HEADERS = "Authorization, Content-Type, X-File-Name";
    // Cho FE đọc được tên file khi tải file (blob)
    private static final String EXPOSED_HEADERS = "Content-Disposition";
    // Trình duyệt nhớ kết quả preflight 1 giờ, không phải hỏi lại mỗi request
    private static final String MAX_AGE_SECONDS = "3600";

    private final Set<String> allowedOrigins;

    // allowedOrigins: danh sách origin cách nhau dấu phẩy, vd "http://localhost:4200,https://sp.example.com"
    public CorsFilter(String allowedOrigins) {
        this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .collect(Collectors.toSet());
    }

    // Thêm header CORS nếu origin hợp lệ; request OPTIONS (preflight) trả 204 luôn, không vào controller
    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        Headers headers = exchange.getResponseHeaders();
        if (origin != null && allowedOrigins.contains(origin)) {
            headers.set("Access-Control-Allow-Origin", origin);
            headers.set("Access-Control-Expose-Headers", EXPOSED_HEADERS);
            headers.set("Vary", "Origin");
        }
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            headers.set("Access-Control-Allow-Methods", ALLOWED_METHODS);
            headers.set("Access-Control-Allow-Headers", ALLOWED_HEADERS);
            headers.set("Access-Control-Max-Age", MAX_AGE_SECONDS);
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }
        chain.doFilter(exchange);
    }

    @Override
    public String description() {
        return "CORS";
    }
}
