package com.src.Shared.Swagger;

import com.src.Shared.Constant.AppConstants;
import com.src.Shared.HttpRequest.File.FileRequest;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.BinarySchema;
import io.swagger.v3.oas.models.media.BooleanSchema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.NumberSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.parameters.PathParameter;
import io.swagger.v3.oas.models.parameters.QueryParameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class OpenApiConfig {

    public static final String SECURITY_SCHEME = "Bearer";

    // Tham số trên đường dẫn dạng {tên}, vd /api/categories/{id}
    private static final Pattern PATH_PARAM = Pattern.compile("\\{(\\w+)}");

    private static final String AUTH_DESCRIPTION = """
            Xác thực bằng JWT, gửi qua header **Authorization**.

            **Cách lấy token:** gọi API `POST /api/auth/login`, copy giá trị `data.accessToken` trong kết quả.

            **Cách nhập:** gõ chữ `Bearer`, một dấu cách, rồi dán token vào ô Value bên dưới.

            Ví dụ: `Bearer eyJhbGciOiJIUzI1NiIs...`

            Token hết hạn sau 8 giờ, hết hạn thì đăng nhập lại để lấy token mới.
            """;

    private OpenApiConfig() {
    }

    // Tài liệu Swagger gốc: tiêu đề và ô Authorize nhập token (dạng giống Swagger bên C#) áp dụng cho mọi API
    public static OpenAPI create() {
        SecurityScheme bearer = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name(AppConstants.AUTH_HEADER)
                .description(AUTH_DESCRIPTION);
        return new OpenAPI()
                .info(new Info().title("Supermarket API").version("v1"))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME, bearer))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME))
                .paths(new Paths());
    }

    // Thêm 1 route vào Swagger, được BaseController gọi khi đăng ký controller
    public static void addRoute(OpenAPI openApi, String method, String path, String tag,
                                Class<?> queryType, Class<?> bodyType, boolean requireAuth) {
        Operation operation = new Operation()
                .addTagsItem(tag)
                .responses(new ApiResponses());
        // API công khai thì bỏ yêu cầu token
        if (!requireAuth) {
            operation.setSecurity(List.of());
        }
        // Mỗi {tên} trên đường dẫn thành 1 ô nhập bắt buộc
        Matcher matcher = PATH_PARAM.matcher(path);
        while (matcher.find()) {
            operation.addParametersItem(new PathParameter().name(matcher.group(1)).schema(new StringSchema()));
        }
        // Mỗi field của class query (kể cả field của lớp cha) thành 1 ô nhập tham số query
        for (Class<?> current = queryType; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> type = field.getType();
                Schema<?> schema;
                if (Collection.class.isAssignableFrom(type) || type.isArray()) {
                    schema = new ArraySchema().items(new StringSchema());
                } else if (type == int.class || type == long.class || type == Integer.class || type == Long.class) {
                    schema = new IntegerSchema();
                } else if (type == boolean.class || type == Boolean.class) {
                    schema = new BooleanSchema();
                } else if (type == double.class || type == float.class || Number.class.isAssignableFrom(type)) {
                    schema = new NumberSchema();
                } else {
                    schema = new StringSchema();
                }
                operation.addParametersItem(new QueryParameter().name(field.getName()).schema(schema));
            }
        }
        // Body là file: Swagger hiện nút chọn file, kèm ô nhập tên file
        if (bodyType == FileRequest.class) {
            operation.addParametersItem(new HeaderParameter().name(AppConstants.FILE_NAME_HEADER).schema(new StringSchema()));
            operation.requestBody(new RequestBody().required(true)
                    .content(new Content().addMediaType("application/octet-stream", new MediaType().schema(new BinarySchema()))));
        } else if (bodyType != null) {
            // Sinh mô tả body từ class DTO để Swagger hiện sẵn form nhập.
            // Dùng readAll để lấy cả class con (vd List<...ItemRequestDto>), read chỉ lấy class ngoài cùng
            ModelConverters.getInstance().readAll(bodyType).forEach(openApi.getComponents()::addSchemas);
            Schema<?> schema = new Schema<>().$ref(bodyType.getSimpleName());
            operation.requestBody(new RequestBody().required(true)
                    .content(new Content().addMediaType("application/json", new MediaType().schema(schema))));
        }
        PathItem pathItem = openApi.getPaths().computeIfAbsent(path, key -> new PathItem());
        pathItem.operation(PathItem.HttpMethod.valueOf(method), operation);
    }
}
