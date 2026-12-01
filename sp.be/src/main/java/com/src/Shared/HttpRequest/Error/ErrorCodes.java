package com.src.Shared.HttpRequest.Error;

// Mã lỗi dùng chung, phần lớn trùng với mã HTTP
public final class ErrorCodes {

    public static final int SYSTEM = 1;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int NOT_FOUND = 404;
    public static final int FOUND = 409;
    public static final int INTERNAL_SERVER_ERROR = 500;

    public static final int MAX_NAME_LENGTH = 601;
    public static final int NO_REQUEST = 701;
    public static final int UNABLE_TO_UNDER_0 = 301;
    public static final int SAME_NAME = 302;

    private ErrorCodes() {
    }
}
