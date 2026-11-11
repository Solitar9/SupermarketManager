package com.src.Shared.Swagger;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

// Phục vụ trang Swagger UI (lấy từ thư viện webjar) và file openapi.json
public class SwaggerHandler implements HttpHandler {

    public static final String BASE_PATH = "/swagger";

    private static final String SPEC_PATH = BASE_PATH + "/openapi.json";
    private static final String WEBJAR_ROOT = "META-INF/resources/webjars/swagger-ui/";
    private static final String WEBJAR_POM = "META-INF/maven/org.webjars/swagger-ui/pom.properties";
    // Chỉ cho phép tên file đơn giản, chặn kiểu "../" để đọc file ngoài thư mục
    private static final Pattern ASSET_NAME = Pattern.compile("[\\w.-]+");
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            ".css", "text/css; charset=UTF-8",
            ".js", "application/javascript; charset=UTF-8",
            ".png", "image/png");
    private static final String INDEX_HTML = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Supermarket API</title>
                <link rel="stylesheet" href="%1$s/swagger-ui.css">
            </head>
            <body>
                <div id="swagger-ui"></div>
                <script src="%1$s/swagger-ui-bundle.js"></script>
                <script>
                    window.ui = SwaggerUIBundle({ url: "%2$s", dom_id: "#swagger-ui", persistAuthorization: true });
                </script>
            </body>
            </html>
            """.formatted(BASE_PATH, SPEC_PATH);

    private final OpenAPI openApi;
    private final String assetRoot;

    public SwaggerHandler(OpenAPI openApi) {
        this.openApi = openApi;
        // Thư mục chứa file giao diện có kèm số phiên bản, đọc phiên bản từ pom.properties của webjar
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(WEBJAR_POM)) {
            if (in == null) {
                throw new IllegalStateException("Thiếu thư viện swagger-ui webjar");
            }
            Properties props = new Properties();
            props.load(in);
            this.assetRoot = WEBJAR_ROOT + props.getProperty("version") + "/";
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được phiên bản swagger-ui", e);
        }
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String contentType;
            byte[] body;
            if (path.equals(BASE_PATH) || path.equals(BASE_PATH + "/")) {
                contentType = "text/html; charset=UTF-8";
                body = INDEX_HTML.getBytes(StandardCharsets.UTF_8);
            } else if (path.equals(SPEC_PATH)) {
                contentType = "application/json; charset=UTF-8";
                body = Json.mapper().writeValueAsBytes(openApi);
            } else {
                String name = path.substring(BASE_PATH.length() + 1);
                InputStream in = ASSET_NAME.matcher(name).matches()
                        ? getClass().getClassLoader().getResourceAsStream(assetRoot + name)
                        : null;
                if (in == null) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }
                try (in) {
                    String extension = name.substring(name.lastIndexOf('.'));
                    contentType = CONTENT_TYPES.getOrDefault(extension, "application/octet-stream");
                    body = in.readAllBytes();
                }
            }

            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }
    }
}
