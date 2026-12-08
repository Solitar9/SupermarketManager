package com.src.Shared.HttpRequest.Error;

import com.src.Shared.Constant.AppConstants;
import java.util.Map;

// Câu thông báo của từng mã lỗi
public final class ErrorMessages {

    private static final Map<Integer, String> MESSAGES = Map.ofEntries(
            Map.entry(ErrorCodes.SYSTEM, "System error"),
            Map.entry(ErrorCodes.BAD_REQUEST, "Bad request"),
            Map.entry(ErrorCodes.UNAUTHORIZED, "Unauthorized"),
            Map.entry(ErrorCodes.NOT_FOUND, "Not found"),
            Map.entry(ErrorCodes.FOUND, "Found"),
            Map.entry(ErrorCodes.INTERNAL_SERVER_ERROR, "Internal server error"),
            Map.entry(ErrorCodes.INVALID_JSON, "Dữ liệu JSON không hợp lệ"),
            Map.entry(ErrorCodes.INVALID_PATH_PARAM, "Tham số trên đường dẫn không hợp lệ"),
            Map.entry(ErrorCodes.INVALID_QUERY_PARAM, "Tham số truy vấn không hợp lệ"),
            Map.entry(ErrorCodes.FILE_REQUIRED, "Vui lòng chọn file cần tải lên"),
            Map.entry(ErrorCodes.LOGIN_FIELDS_REQUIRED, "Vui lòng nhập tên đăng nhập và mật khẩu"),
            Map.entry(ErrorCodes.PROFILE_FIELDS_REQUIRED, "Vui lòng nhập tên đăng nhập và họ tên"),
            Map.entry(ErrorCodes.PROFILE_FIELDS_TOO_LONG, "Tên đăng nhập tối đa 50 ký tự, họ tên tối đa 100 ký tự"),
            Map.entry(ErrorCodes.PASSWORD_FIELDS_REQUIRED, "Vui lòng nhập mật khẩu hiện tại và mật khẩu mới"),
            Map.entry(ErrorCodes.PASSWORD_TOO_SHORT, "Mật khẩu mới phải có ít nhất 6 ký tự"),
            Map.entry(ErrorCodes.WRONG_CURRENT_PASSWORD, "Mật khẩu hiện tại không đúng"),
            Map.entry(ErrorCodes.CATEGORY_NAME_REQUIRED, "Tên danh mục không được để trống"),
            Map.entry(ErrorCodes.CATEGORY_NAME_TOO_LONG, "Tên danh mục tối đa 100 ký tự"),
            Map.entry(ErrorCodes.CATEGORY_DESCRIPTION_TOO_LONG, "Mô tả danh mục tối đa 255 ký tự"),
            Map.entry(ErrorCodes.PRODUCT_FIELDS_REQUIRED, "Chưa điền đầy đủ thông tin cần thiết"),
            Map.entry(ErrorCodes.PRODUCT_FIELDS_TOO_LONG, "Mã tối đa 50 ký tự, tên tối đa 200 ký tự, đơn vị tính tối đa 20 ký tự"),
            Map.entry(ErrorCodes.PRODUCT_CODE_EXISTED, "Mã mặt hàng đã tồn tại"),
            Map.entry(ErrorCodes.PRODUCT_PRICE_INVALID, "Giá bán phải lớn hơn 0"),
            Map.entry(ErrorCodes.PRODUCT_TOO_MANY_IMAGES, "Mỗi mặt hàng tối đa " + AppConstants.MAX_IMAGES_PER_PRODUCT + " ảnh"),
            Map.entry(ErrorCodes.PRODUCT_IMAGE_NOT_OWNED, "Ảnh cần xoá không thuộc mặt hàng này"),
            Map.entry(ErrorCodes.PRODUCT_TAG_INVALID, "Tag mặt hàng không hợp lệ"),
            Map.entry(ErrorCodes.DATE_INVALID, "Ngày không đúng định dạng yyyy-MM-dd"),
            Map.entry(ErrorCodes.DATE_RANGE_INVALID, "Ngày bắt đầu không được lớn hơn ngày kết thúc"),
            Map.entry(ErrorCodes.CATEGORY_NOT_EMPTY, "Không thể xoá danh mục còn mặt hàng"),
            Map.entry(ErrorCodes.PRODUCT_DISCOUNT_INVALID, "Phần trăm giảm giá từ 0 đến 99"),
            Map.entry(ErrorCodes.IMPORT_SUPPLIER_INVALID, "Tên nhà cung cấp bắt buộc, tối đa 200 ký tự"),
            Map.entry(ErrorCodes.IMPORT_NOTE_TOO_LONG, "Ghi chú tối đa 500 ký tự"),
            Map.entry(ErrorCodes.IMPORT_ITEMS_REQUIRED, "Phiếu nhập phải có ít nhất 1 dòng"),
            Map.entry(ErrorCodes.IMPORT_ITEM_INVALID, "Mỗi dòng cần mặt hàng, số lượng > 0 và giá nhập >= 0"),
            Map.entry(ErrorCodes.IMPORT_PRODUCT_DUPLICATED, "Một mặt hàng chỉ được nằm ở 1 dòng"),
            Map.entry(ErrorCodes.IMPORT_PRODUCT_INACTIVE, "Mặt hàng đã ngừng kinh doanh"),
            Map.entry(ErrorCodes.ADJUSTMENT_FIELDS_REQUIRED, "Vui lòng chọn mặt hàng, nhập số thực tế và lý do"),
            Map.entry(ErrorCodes.ADJUSTMENT_REASON_TOO_LONG, "Lý do tối đa 255 ký tự"),
            Map.entry(ErrorCodes.ADJUSTMENT_QUANTITY_INVALID, "Số lượng thực tế không được âm"),
            Map.entry(ErrorCodes.ADJUSTMENT_UNCHANGED, "Số thực tế đang bằng tồn kho, không cần điều chỉnh"),
            Map.entry(ErrorCodes.ORDER_ITEMS_REQUIRED, "Đơn hàng phải có ít nhất 1 mặt hàng"),
            Map.entry(ErrorCodes.ORDER_ITEM_INVALID, "Mỗi dòng cần mặt hàng và số lượng > 0"),
            Map.entry(ErrorCodes.ORDER_PRODUCT_DUPLICATED, "Một mặt hàng chỉ được nằm ở 1 dòng"),
            Map.entry(ErrorCodes.ORDER_PRODUCT_INACTIVE, "Mặt hàng đã ngừng kinh doanh"),
            Map.entry(ErrorCodes.ORDER_OUT_OF_STOCK, "Không đủ hàng trong kho"),
            Map.entry(ErrorCodes.ORDER_NOT_PENDING, "Đơn hàng không còn ở trạng thái chờ thanh toán"),
            Map.entry(ErrorCodes.PAYMENT_METHOD_UNSUPPORTED, "Phương thức thanh toán chưa được hỗ trợ"),
            Map.entry(ErrorCodes.PAYMENT_CASH_NOT_ENOUGH, "Tiền khách đưa chưa đủ"),
            Map.entry(ErrorCodes.ORDER_CANCEL_REASON_TOO_LONG, "Lý do huỷ tối đa 255 ký tự"),
            Map.entry(ErrorCodes.ORDER_STATUS_INVALID, "Trạng thái đơn hàng không hợp lệ"),
            Map.entry(ErrorCodes.PAYMENT_GATEWAY_NOT_CONFIGURED, "Chưa cấu hình thanh toán chuyển khoản (sepay.* trong application.properties)"),
            Map.entry(ErrorCodes.PAYMENT_GATEWAY_ERROR, "Không kết nối được cổng thanh toán, thử lại sau"),
            Map.entry(ErrorCodes.ORDER_NOT_PAID, "Chỉ xuất hoá đơn cho đơn đã thanh toán"),
            Map.entry(ErrorCodes.DASHBOARD_YEAR_INVALID, "Năm không hợp lệ: từ 2000 đến 2100, khoảng tối đa 20 năm"),
            Map.entry(ErrorCodes.IMAGE_TYPE_INVALID, "Chỉ nhận ảnh JPEG, PNG hoặc WEBP"),
            Map.entry(ErrorCodes.IMAGE_BASE64_INVALID, "Dữ liệu ảnh không đúng định dạng Base64"),
            Map.entry(ErrorCodes.IMAGE_SIZE_INVALID, "Ảnh không được rỗng và không quá 5 MB"),
            Map.entry(ErrorCodes.REPORT_RANGE_TOO_LONG, "Chỉ xem báo cáo tối đa 1 năm mỗi lần"),
            Map.entry(ErrorCodes.FILE_URL_FAILED, "Không tạo được link xem file"),
            Map.entry(ErrorCodes.FILE_UPLOAD_FAILED, "Không tải được file lên, vui lòng thử lại"));

    private ErrorMessages() {
    }

    public static String getMessage(int code) {
        return MESSAGES.getOrDefault(code, "Unknown error");
    }
}
