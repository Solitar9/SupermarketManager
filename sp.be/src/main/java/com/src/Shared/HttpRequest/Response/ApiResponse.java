package com.src.Shared.HttpRequest.Response;

// Khung JSON chung cho mọi API: { status, data, code, message }
public class ApiResponse<T> {

    private StatusCodeE status;
    private T data;
    private int code;
    private String message;

    public ApiResponse(StatusCodeE status, T data, int code, String message) {
        this.status = status;
        this.data = data;
        this.code = code;
        this.message = message;
    }

    // Dùng khi xử lý thành công
    public ApiResponse(T data) {
        this(StatusCodeE.SUCCESS, data, 200, "Ok");
    }

    public ApiResponse() {
        this(StatusCodeE.SUCCESS, null, 200, "Ok");
    }

    public StatusCodeE getStatus() {
        return status;
    }

    public void setStatus(StatusCodeE status) {
        this.status = status;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
