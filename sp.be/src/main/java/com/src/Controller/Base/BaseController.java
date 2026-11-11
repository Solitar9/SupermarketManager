package com.src.Controller.Base;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.src.Controller.Filter.AuthFilter;
import com.src.Exception.BaseException;
import com.src.Exception.UserFriendlyException;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import com.src.Shared.HttpRequest.Error.ErrorMessages;
import com.src.Shared.HttpRequest.Response.ApiResponse;
import com.src.Shared.HttpRequest.Response.StatusCodeE;
import com.src.Shared.Swagger.OpenApiConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import io.swagger.v3.oas.models.OpenAPI;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

// Lớp cha của mọi controller: khai báo route, kiểm tra token, đọc/ghi JSON, bắt lỗi trả về ApiResponse
public abstract class BaseController implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(BaseController.class.getName());
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private record Route(String method, String path, boolean requireAuth, Class<?> bodyType,
                         Function<HttpExchange, Object> action) {
    }

    private final String basePath;
    private final AuthFilter authFilter;
    private final List<Route> routes = new ArrayList<>();

    protected BaseController(String basePath, AuthFilter authFilter) {
        this.basePath = AppConstants.API_PREFIX + basePath;
        this.authFilter = authFilter;
    }

    protected void get(String path, boolean requireAuth, Function<HttpExchange, Object> action) {
        routes.add(new Route("GET", path, requireAuth, null, action));
    }

    protected void post(String path, boolean requireAuth, Class<?> bodyType, Function<HttpExchange, Object> action) {
        routes.add(new Route("POST", path, requireAuth, bodyType, action));
    }

    protected void put(String path, boolean requireAuth, Class<?> bodyType, Function<HttpExchange, Object> action) {
        routes.add(new Route("PUT", path, requireAuth, bodyType, action));
    }

    // Gắn controller vào server và thêm các route vào Swagger
    public void register(HttpServer server, OpenAPI openApi) {
        server.createContext(basePath, this);
        String tag = getClass().getSimpleName().replace("Controller", "");
        for (Route route : routes) {
            OpenApiConfig.addRoute(openApi, route.method(), basePath + route.path(), tag,
                    route.bodyType(), route.requireAuth());
        }
    }

    // Mọi request có đường dẫn bắt đầu bằng basePath đều đi qua đây
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String request = exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath();
            int httpStatus;
            ApiResponse<Object> response;
            try {
                String method = exchange.getRequestMethod();
                String path = exchange.getRequestURI().getPath().substring(basePath.length());
                Route route = routes.stream()
                        .filter(r -> r.method().equals(method) && r.path().equals(path))
                        .findFirst()
                        .orElseThrow(() -> new BaseException(ErrorCodes.NOT_FOUND));
                if (route.requireAuth()) {
                    authFilter.authenticate(exchange);
                }
                httpStatus = 200;
                response = new ApiResponse<>(route.action().apply(exchange));
                LOG.info(request + " -> " + httpStatus);
            } catch (BaseException e) {
                int errorCode = e.getErrorCode();
                String message = e.getMessage() != null ? e.getMessage() : ErrorMessages.getMessage(errorCode);
                // Mã lỗi trùng mã HTTP (400, 401, 404...) thì dùng luôn, còn lại trả 400
                httpStatus = errorCode >= 400 && errorCode < 600 ? errorCode : 400;
                response = new ApiResponse<>(StatusCodeE.ERROR, null, errorCode, message);
                // Lỗi do người dùng gửi sai (thiếu token, sai dữ liệu...) -> WARNING màu vàng
                LOG.warning(request + " -> " + httpStatus + " " + message);
            } catch (RuntimeException e) {
                // Lỗi do code (bug) -> SEVERE màu đỏ, kèm stack trace
                LOG.log(Level.SEVERE, request + " -> 500", e);
                httpStatus = 500;
                response = new ApiResponse<>(StatusCodeE.ERROR, null, ErrorCodes.INTERNAL_SERVER_ERROR,
                        ErrorMessages.getMessage(ErrorCodes.INTERNAL_SERVER_ERROR));
            }

            byte[] body = GSON.toJson(response).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(httpStatus, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }
    }

    protected <T> T readBody(HttpExchange exchange, Class<T> type) {
        try (Reader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, type);
        } catch (JsonParseException e) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Dữ liệu JSON không hợp lệ");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Id user do AuthFilter lưu lại sau khi kiểm tra token
    protected Long currentUserId(HttpExchange exchange) {
        return (Long) exchange.getAttribute(AppConstants.ATTR_CURRENT_USER);
    }
}
