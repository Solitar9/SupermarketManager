package com.src.Shared.HttpRequest.File;

import java.io.InputStream;

// File FE gửi lên: body của request là nội dung file (không dùng multipart).
// Đọc bằng BaseController.readFile(exchange), luồng content chỉ đọc được 1 lần
public class FileRequest {

    private final String fileName;
    private final String contentType;
    private final long size;
    private final InputStream content;

    public FileRequest(String fileName, String contentType, long size, InputStream content) {
        this.fileName = fileName;
        this.contentType = contentType;
        this.size = size;
        this.content = content;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSize() {
        return size;
    }

    public InputStream getContent() {
        return content;
    }
}
