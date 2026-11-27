package com.src.Shared.HttpRequest.Error;

import java.util.Map;

// Câu thông báo mặc định của từng mã lỗi, dùng khi exception không truyền message riêng
public final class ErrorMessages {

    private static final Map<Integer, String> MESSAGES = Map.of(
            ErrorCodes.SYSTEM, "System error",
            ErrorCodes.BAD_REQUEST, "Bad request",
            ErrorCodes.UNAUTHORIZED, "Unauthorized",
            ErrorCodes.NOT_FOUND, "Not found",
            ErrorCodes.FOUND, "Found",
            ErrorCodes.INTERNAL_SERVER_ERROR, "Internal server error",
            ErrorCodes.MAX_NAME_LENGTH_LENGTH, "Độ dài của tên danh mục đang bị quá dài");



    private ErrorMessages() {
    }

    public static String getMessage(int code) {
        return MESSAGES.getOrDefault(code, "Unknown error");
    }
}
