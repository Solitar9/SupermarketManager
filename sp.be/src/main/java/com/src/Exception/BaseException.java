package com.src.Exception;

// Exception gốc của app, mang theo mã lỗi để BaseController trả về ApiResponse
public class BaseException extends RuntimeException {

    private final int errorCode;
    private final String messageLocalize;
    private String errorMessage;
    private String[] listParam;

    public BaseException(int errorCode) {
        this.errorCode = errorCode;
        this.messageLocalize = null;
    }

    public BaseException(int errorCode, String messageLocalize) {
        this.errorCode = errorCode;
        this.messageLocalize = messageLocalize;
    }

    public BaseException(int errorCode, String... listParam) {
        this.errorCode = errorCode;
        this.messageLocalize = null;
        this.listParam = listParam;
    }

    public int getErrorCode() {
        return errorCode;
    }

    public String getMessageLocalize() {
        return messageLocalize;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String[] getListParam() {
        return listParam;
    }

    public void setListParam(String[] listParam) {
        this.listParam = listParam;
    }
}
