package com.src.Shared.Constant;

import java.time.Duration;
import java.util.Map;

public final class AppConstants {

    // API và xác thực
    public static final String API_PREFIX = "/api";
    public static final String AUTH_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    // Tên thuộc tính lưu id user đã đăng nhập trong request
    public static final String ATTR_CURRENT_USER = "currentUser";
    // Tên thuộc tính lưu các tham số trên đường dẫn (vd {id}) của request
    public static final String ATTR_PATH_PARAMS = "pathParams";
    // Header FE gửi kèm khi upload file để BE biết tên file gốc
    public static final String FILE_NAME_HEADER = "X-File-Name";

    public static final Duration JWT_TTL = Duration.ofHours(8);

    // Ảnh sản phẩm
    public static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    public static final int MAX_IMAGES_PER_PRODUCT = 5;
    public static final Duration PRESIGNED_URL_TTL = Duration.ofHours(1);
    public static final String PRODUCT_IMAGE_FOLDER = "products";
    public static final Map<String, String> IMAGE_EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    // Thanh toán online: quá 15 phút chưa trả thì hết hạn
    public static final Duration ONLINE_PAYMENT_TTL = Duration.ofMinutes(15);
    public static final int PAYMENT_EXPIRE_JOB_INTERVAL_SECONDS = 60;

    // Tiền tố mã đơn hàng (DH...) và mã phiếu nhập (PN...)
    public static final String ORDER_CODE_PREFIX = "DH";
    public static final String IMPORT_CODE_PREFIX = "PN";

    // Font có dấu tiếng Việt để in hóa đơn PDF
    public static final String INVOICE_FONT_PATH = "fonts/DejaVuSans.ttf";

    private AppConstants() {
    }
}
