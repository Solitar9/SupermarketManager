package com.src.Shared.HttpRequest.File;

// File trả về cho FE tải xuống (vd hoá đơn PDF).
// Route trả về FileResponse thì BaseController ghi thẳng nội dung file, không bọc trong ApiResponse
public class FileResponse {

    private final byte[] content;
    private final String contentType;
    private final String fileName;

    public FileResponse(byte[] content, String contentType, String fileName) {
        this.content = content;
        this.contentType = contentType;
        this.fileName = fileName;
    }

    public byte[] getContent() {
        return content;
    }

    public String getContentType() {
        return contentType;
    }

    public String getFileName() {
        return fileName;
    }
}
