package com.src.Controller.Base;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.src.Controller.Filter.AuthFilter;
import com.src.Exception.BaseException;
import com.src.Exception.UserFriendlyException;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import com.src.Shared.HttpRequest.Error.ErrorMessages;
import com.src.Shared.HttpRequest.File.FileRequest;
import com.src.Shared.HttpRequest.File.FileResponse;
import com.src.Shared.HttpRequest.Response.ApiResponse;
import com.src.Shared.HttpRequest.Response.StatusCodeE;
import com.src.Shared.Swagger.OpenApiConfig;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import io.swagger.v3.oas.models.OpenAPI;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

// Lớp cha của mọi controller: khai báo route, kiểm tra token, đọc path/query/body/file,
// ghi kết quả ra JSON (ApiResponse) hoặc file, bắt lỗi trả về ApiResponse
public abstract class BaseController implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(BaseController.class.getName());
    // Gson không tự ghi được LocalDateTime nên khai báo ghi ra chuỗi dạng 2026-12-07T18:30:00
    private static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (value, type, context) -> new JsonPrimitive(value.toString()))
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (value, type, context) -> new JsonPrimitive(value.toString()))
            .create();

    // queryType: class chứa các tham số query (để hiện trên Swagger), không có thì null.
    // bodyType: class của body JSON, hoặc FileRequest nếu body là file, không có body thì null
    private record Route(String method, String path, boolean requireAuth, Class<?> queryType, Class<?> bodyType,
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
        routes.add(new Route("GET", path, requireAuth, null, null, action));
    }

    // GET có tham số query, queryType là class DTO chứa các tham số (vd BaseRequestPagingDto)
    protected void get(String path, boolean requireAuth, Class<?> queryType, Function<HttpExchange, Object> action) {
        routes.add(new Route("GET", path, requireAuth, queryType, null, action));
    }

    protected void post(String path, boolean requireAuth, Class<?> bodyType, Function<HttpExchange, Object> action) {
        routes.add(new Route("POST", path, requireAuth, null, bodyType, action));
    }

    // POST có body là nội dung file (không dùng multipart), đọc trong action bằng readFile(exchange)
    protected void postFile(String path, boolean requireAuth, Function<HttpExchange, Object> action) {
        routes.add(new Route("POST", path, requireAuth, null, FileRequest.class, action));
    }

    protected void put(String path, boolean requireAuth, Class<?> bodyType, Function<HttpExchange, Object> action) {
        routes.add(new Route("PUT", path, requireAuth, null, bodyType, action));
    }

    protected void delete(String path, boolean requireAuth, Function<HttpExchange, Object> action) {
        routes.add(new Route("DELETE", path, requireAuth, null, null, action));
    }

    // Gắn controller vào server và thêm các route vào Swagger,
    // trả về context để Main gắn thêm filter dùng chung (vd CORS)
    public HttpContext register(HttpServer server, OpenAPI openApi) {
        HttpContext context = server.createContext(basePath, this);
        String tag = getClass().getSimpleName().replace("Controller", "");
        for (Route route : routes) {
            OpenApiConfig.addRoute(openApi, route.method(), basePath + route.path(), tag,
                    route.queryType(), route.bodyType(), route.requireAuth());
        }
        return context;
    }

    // Mọi request có đường dẫn bắt đầu bằng basePath đều đi qua đây
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String method = exchange.getRequestMethod();
            String request = method + " " + exchange.getRequestURI().getPath();
            int httpStatus;
            Object result = null;
            ApiResponse<Object> errorResponse = null;
            try {
                String path = exchange.getRequestURI().getPath().substring(basePath.length());
                // Ưu tiên route khớp hoàn toàn (vd /me) hơn route có tham số (vd /{id})
                Route route = null;
                Map<String, String> pathParams = null;
                for (Route candidate : routes) {
                    Map<String, String> params = candidate.method().equals(method)
                            ? matchPath(candidate.path(), path)
                            : null;
                    if (params != null && (route == null || params.isEmpty())) {
                        route = candidate;
                        pathParams = params;
                        if (params.isEmpty()) {
                            break;
                        }
                    }
                }
                if (route == null) {
                    throw new BaseException(ErrorCodes.NOT_FOUND);
                }
                exchange.setAttribute(AppConstants.ATTR_PATH_PARAMS, pathParams);
                if (route.requireAuth()) {
                    authFilter.authenticate(exchange);
                }
                result = route.action().apply(exchange);
                httpStatus = 200;
                LOG.info(request + " -> " + httpStatus);
            } catch (BaseException e) {
                int errorCode = e.getErrorCode();
                String message = e.getMessage() != null ? e.getMessage() : ErrorMessages.getMessage(errorCode);
                // Mã lỗi trùng mã HTTP (400, 401, 404...) thì dùng luôn, còn lại trả 400
                httpStatus = errorCode >= 400 && errorCode < 600 ? errorCode : 400;
                errorResponse = new ApiResponse<>(StatusCodeE.ERROR, null, errorCode, message);
                // Lỗi do người dùng gửi sai (thiếu token, sai dữ liệu...) -> WARNING màu vàng
                LOG.warning(request + " -> " + httpStatus + " " + message);
            } catch (RuntimeException e) {
                // Lỗi do code (bug) -> SEVERE màu đỏ, kèm stack trace
                LOG.log(Level.SEVERE, request + " -> 500", e);
                httpStatus = 500;
                errorResponse = new ApiResponse<>(StatusCodeE.ERROR, null, ErrorCodes.INTERNAL_SERVER_ERROR,
                        ErrorMessages.getMessage(ErrorCodes.INTERNAL_SERVER_ERROR));
            }

            byte[] body;
            // Route trả về FileResponse -> ghi thẳng nội dung file để trình duyệt tải xuống
            if (errorResponse == null && result instanceof FileResponse file) {
                String encodedName = URLEncoder.encode(file.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");
                body = file.getContent();
                exchange.getResponseHeaders().set("Content-Type", file.getContentType());
                exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename*=UTF-8''" + encodedName);
            } else {
                ApiResponse<Object> response = errorResponse != null ? errorResponse : new ApiResponse<>(result);
                body = GSON.toJson(response).getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            }
            exchange.sendResponseHeaders(httpStatus, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }
    }

    // So khớp đường dẫn khai báo (vd /{id}/images/{imageId}) với đường dẫn thật (vd /12/images/3).
    // Khớp thì trả về các tham số {id=12, imageId=3} (không có tham số thì Map rỗng), không khớp trả về null
    protected static Map<String, String> matchPath(String routePath, String requestPath) {
        String[] routeParts = routePath.split("/");
        String[] requestParts = requestPath.split("/");
        if (routeParts.length != requestParts.length) {
            return null;
        }
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < routeParts.length; i++) {
            String part = routeParts[i];
            if (part.startsWith("{") && part.endsWith("}")) {
                params.put(part.substring(1, part.length() - 1),
                        URLDecoder.decode(requestParts[i], StandardCharsets.UTF_8));
            } else if (!part.equals(requestParts[i])) {
                return null;
            }
        }
        return params;
    }

    protected <T> T readBody(HttpExchange exchange, Class<T> type) {
        try (Reader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, type);
        } catch (JsonParseException e) {
            throw new UserFriendlyException(ErrorCodes.INVALID_JSON);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Lấy tham số trên đường dẫn, vd route /{id}, request /12 -> pathParam(exchange, "id") = "12"
    @SuppressWarnings("unchecked")
    protected String pathParam(HttpExchange exchange, String name) {
        Map<String, String> params = (Map<String, String>) exchange.getAttribute(AppConstants.ATTR_PATH_PARAMS);
        return params == null ? null : params.get(name);
    }

    // Lấy tham số trên đường dẫn dạng số (thường là id), sai định dạng thì báo lỗi 400
    protected Long pathParamLong(HttpExchange exchange, String name) {
        try {
            return Long.valueOf(pathParam(exchange, name));
        } catch (NumberFormatException e) {
            throw new UserFriendlyException(ErrorCodes.INVALID_PATH_PARAM);
        }
    }

    // Đọc chuỗi query (vd ?keyword=sữa&sort=name&sort=price) thành Map: tên -> danh sách giá trị
    protected Map<String, List<String>> queryParams(HttpExchange exchange) {
        Map<String, List<String>> params = new LinkedHashMap<>();
        String query = exchange.getRequestURI().getRawQuery();
        if (query == null || query.isBlank()) {
            return params;
        }
        try {
            for (String pair : query.split("&")) {
                if (pair.isEmpty()) {
                    continue;
                }
                int index = pair.indexOf('=');
                String name = URLDecoder.decode(index < 0 ? pair : pair.substring(0, index), StandardCharsets.UTF_8);
                String value = index < 0 ? "" : URLDecoder.decode(pair.substring(index + 1), StandardCharsets.UTF_8);
                params.computeIfAbsent(name, key -> new ArrayList<>()).add(value);
            }
        } catch (IllegalArgumentException e) {
            throw new UserFriendlyException(ErrorCodes.INVALID_QUERY_PARAM);
        }
        return params;
    }

    // Lấy 1 tham số query (vd ?year=2026 -> queryParam(exchange, "year") = "2026"), không có thì trả về null
    protected String queryParam(HttpExchange exchange, String name) {
        List<String> values = queryParams(exchange).get(name);
        return values == null ? null : values.getFirst();
    }

    // Đọc toàn bộ query thành object DTO (vd BaseRequestPagingDto), tham số rỗng thì bỏ qua.
    // Field kiểu List/mảng nhận được nhiều giá trị (vd ?sort=name&sort=price)
    protected <T> T readQuery(HttpExchange exchange, Class<T> type) {
        JsonObject json = new JsonObject();
        for (Map.Entry<String, List<String>> param : queryParams(exchange).entrySet()) {
            List<String> values = param.getValue().stream().filter(value -> !value.isBlank()).toList();
            if (values.isEmpty()) {
                continue;
            }
            // Tìm field cùng tên trong class DTO (kể cả lớp cha) để biết field đó nhận 1 hay nhiều giá trị
            boolean isMany = false;
            for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    if (field.getName().equals(param.getKey())) {
                        isMany = Collection.class.isAssignableFrom(field.getType()) || field.getType().isArray();
                    }
                }
            }
            if (isMany) {
                JsonArray array = new JsonArray();
                values.forEach(array::add);
                json.add(param.getKey(), array);
            } else {
                json.addProperty(param.getKey(), values.getLast());
            }
        }
        try {
            return GSON.fromJson(json, type);
        } catch (JsonParseException e) {
            throw new UserFriendlyException(ErrorCodes.INVALID_QUERY_PARAM);
        }
    }

    // Đọc file upload: body là nội dung file, loại file lấy từ header Content-Type, kích thước từ Content-Length,
    // tên file lấy từ header X-File-Name (FE mã hoá bằng encodeURIComponent để giữ được tiếng Việt)
    protected FileRequest readFile(HttpExchange exchange) {
        Headers headers = exchange.getRequestHeaders();
        String contentType = headers.getFirst("Content-Type");
        String contentLength = headers.getFirst("Content-Length");
        String fileName = headers.getFirst(AppConstants.FILE_NAME_HEADER);
        long size;
        try {
            size = contentLength == null ? 0 : Long.parseLong(contentLength);
        } catch (NumberFormatException e) {
            size = 0;
        }
        if (contentType == null || size <= 0) {
            throw new UserFriendlyException(ErrorCodes.FILE_REQUIRED);
        }
        return new FileRequest(
                fileName == null ? null : URLDecoder.decode(fileName, StandardCharsets.UTF_8),
                contentType.split(";")[0].trim(),
                size,
                exchange.getRequestBody());
    }

    // Id user do AuthFilter lưu lại sau khi kiểm tra token
    protected Long currentUserId(HttpExchange exchange) {
        return (Long) exchange.getAttribute(AppConstants.ATTR_CURRENT_USER);
    }
}
