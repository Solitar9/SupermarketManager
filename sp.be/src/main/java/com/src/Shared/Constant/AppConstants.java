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
    public static final String CATEGORY_IMAGE_FOLDER = "categories";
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

    // Thanh toán chuyển khoản: nội dung chuyển khoản = tiền tố + id lần thanh toán, vd SPM00000012
    public static final String TRANSFER_CODE_PREFIX = "SPM";
    public static final int TRANSFER_EXPIRE_MINUTES = 15;
    // Chấp nhận giờ ngân hàng lệch với giờ máy chủ vài phút
    public static final int TRANSFER_CLOCK_SKEW_MINUTES = 2;
    public static final String IMPORT_CODE_PREFIX = "PN";

    // Cảnh báo kho: tồn dưới mức này là sắp hết; hạn còn dưới số ngày này là sắp hết hạn; nhập quá số ngày này là tồn lâu
    public static final int MAX_REPORT_DAYS = 366;
    public static final int LOW_STOCK_THRESHOLD = 10;
    public static final int NEAR_EXPIRY_DAYS = 15;
    public static final int OLD_STOCK_DAYS = 60;
    // Mức giảm gợi ý, chủ tiệm sửa được khi duyệt
    public static final int SUGGESTED_DISCOUNT_NEAR_EXPIRY = 20;
    public static final int SUGGESTED_DISCOUNT_OLD_STOCK = 10;
    // Số năm tối đa của một lần thống kê theo năm
    public static final int MAX_REVENUE_YEARS = 20;

    // Font có dấu tiếng Việt để in hóa đơn PDF
    public static final String INVOICE_FONT_PATH = "fonts/DejaVuSans.ttf";

    private AppConstants() {
    }
}
