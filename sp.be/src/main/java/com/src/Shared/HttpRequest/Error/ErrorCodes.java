package com.src.Shared.HttpRequest.Error;

// Mã lỗi của app. Mã trong khoảng 400-599 cũng là mã HTTP trả về, mã khác thì HTTP 400.
// Mỗi lỗi nghiệp vụ một mã riêng, thêm theo nhóm và khai báo câu thông báo trong ErrorMessages
public final class ErrorCodes {

    public static final int SYSTEM = 1;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int NOT_FOUND = 404;
    public static final int FOUND = 409;
    public static final int INTERNAL_SERVER_ERROR = 500;


    // Dữ liệu request chung
    public static final int INVALID_JSON = 1001;
    public static final int INVALID_PATH_PARAM = 1002;
    public static final int INVALID_QUERY_PARAM = 1003;
    public static final int FILE_REQUIRED = 1004;
    public static final int DATE_INVALID = 1005;
    public static final int DATE_RANGE_INVALID = 1006;

    // Tài khoản
    public static final int LOGIN_FIELDS_REQUIRED = 1101;
    public static final int PROFILE_FIELDS_REQUIRED = 1102;
    public static final int PROFILE_FIELDS_TOO_LONG = 1103;
    public static final int PASSWORD_FIELDS_REQUIRED = 1104;
    public static final int PASSWORD_TOO_SHORT = 1105;
    public static final int WRONG_CURRENT_PASSWORD = 1106;

    // Danh mục
    public static final int CATEGORY_NAME_REQUIRED = 1201;
    public static final int CATEGORY_NAME_TOO_LONG = 1202;
    public static final int CATEGORY_DESCRIPTION_TOO_LONG = 1203;
    public static final int CATEGORY_NOT_EMPTY = 1204;

    // Mặt hàng
    public static final int PRODUCT_FIELDS_REQUIRED = 1301;
    public static final int PRODUCT_FIELDS_TOO_LONG = 1302;
    public static final int PRODUCT_CODE_EXISTED = 1303;
    public static final int PRODUCT_PRICE_INVALID = 1305;
    public static final int PRODUCT_TOO_MANY_IMAGES = 1306;
    public static final int PRODUCT_IMAGE_NOT_OWNED = 1307;
    public static final int PRODUCT_TAG_INVALID = 1308;
    public static final int PRODUCT_DISCOUNT_INVALID = 1309;

    // Ảnh tải lên
    public static final int IMAGE_TYPE_INVALID = 1401;
    public static final int IMAGE_BASE64_INVALID = 1402;
    public static final int IMAGE_SIZE_INVALID = 1403;

    // Phiếu nhập
    public static final int IMPORT_SUPPLIER_INVALID = 1501;
    public static final int IMPORT_NOTE_TOO_LONG = 1502;
    public static final int IMPORT_ITEMS_REQUIRED = 1503;
    public static final int IMPORT_ITEM_INVALID = 1504;
    public static final int IMPORT_PRODUCT_DUPLICATED = 1505;
    public static final int IMPORT_PRODUCT_INACTIVE = 1506;

    // Điều chỉnh tồn kho
    public static final int ADJUSTMENT_FIELDS_REQUIRED = 1601;
    public static final int ADJUSTMENT_REASON_TOO_LONG = 1602;
    public static final int ADJUSTMENT_QUANTITY_INVALID = 1603;
    public static final int ADJUSTMENT_UNCHANGED = 1604;

    // Đơn hàng và thanh toán
    public static final int ORDER_ITEMS_REQUIRED = 1701;
    public static final int ORDER_ITEM_INVALID = 1702;
    public static final int ORDER_PRODUCT_DUPLICATED = 1703;
    public static final int ORDER_PRODUCT_INACTIVE = 1704;
    public static final int ORDER_OUT_OF_STOCK = 1705;
    public static final int ORDER_NOT_PENDING = 1706;
    public static final int PAYMENT_METHOD_UNSUPPORTED = 1707;
    public static final int PAYMENT_CASH_NOT_ENOUGH = 1708;
    public static final int ORDER_CANCEL_REASON_TOO_LONG = 1709;
    public static final int ORDER_STATUS_INVALID = 1710;
    public static final int PAYMENT_GATEWAY_NOT_CONFIGURED = 1711;
    public static final int PAYMENT_GATEWAY_ERROR = 1712;
    public static final int ORDER_NOT_PAID = 1713;

    // Thống kê
    public static final int DASHBOARD_YEAR_INVALID = 1801;
    public static final int REPORT_RANGE_TOO_LONG = 1802;

    // Kho lưu file (trùng mã HTTP lỗi phía server)
    public static final int FILE_URL_FAILED = 502;
    public static final int FILE_UPLOAD_FAILED = 507;

    private ErrorCodes() {
    }
}
