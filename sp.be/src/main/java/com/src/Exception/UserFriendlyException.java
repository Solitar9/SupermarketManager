package com.src.Exception;

import com.src.Shared.HttpRequest.Error.ErrorMessages;

// Lỗi nghiệp vụ, message hiển thị được cho người dùng.
// Không truyền message thì lấy câu mặc định theo mã lỗi trong ErrorMessages
public class UserFriendlyException extends BaseException {

    public UserFriendlyException(int errorCode) {
        super(errorCode);
    }

    public UserFriendlyException(int errorCode, String message) {
        super(errorCode, message);
    }

    @Override
    public String getMessage() {
        String messageLocalize = getMessageLocalize();
        return messageLocalize == null || messageLocalize.isBlank()
                ? ErrorMessages.getMessage(getErrorCode())
                : messageLocalize;
    }
}
