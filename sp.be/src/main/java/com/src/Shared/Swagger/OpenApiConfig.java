package com.src.Shared.Swagger;

import com.src.Shared.Constant.AppConstants;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.List;

public final class OpenApiConfig {

    public static final String SECURITY_SCHEME = "Bearer";

    private static final String AUTH_DESCRIPTION = """
            Xác thực bằng JWT, gửi qua header **Authorization**.

            **Cách lấy token:** gọi API `POST /api/auth/login`, copy giá trị `access_token` trong kết quả.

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
                                Class<?> bodyType, boolean requireAuth) {
        Operation operation = new Operation()
                .addTagsItem(tag)
                .responses(new ApiResponses());
        // API công khai thì bỏ yêu cầu token
        if (!requireAuth) {
            operation.setSecurity(List.of());
        }
        // Sinh mô tả body từ class DTO để Swagger hiện sẵn form nhập
        if (bodyType != null) {
            ModelConverters.getInstance().read(bodyType).forEach(openApi.getComponents()::addSchemas);
            Schema<?> schema = new Schema<>().$ref(bodyType.getSimpleName());
            operation.requestBody(new RequestBody().required(true)
                    .content(new Content().addMediaType("application/json", new MediaType().schema(schema))));
        }
        PathItem pathItem = openApi.getPaths().computeIfAbsent(path, key -> new PathItem());
        pathItem.operation(PathItem.HttpMethod.valueOf(method), operation);
    }
}
