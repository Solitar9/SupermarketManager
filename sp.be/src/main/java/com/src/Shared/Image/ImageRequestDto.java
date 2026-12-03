package com.src.Shared.Image;

// Đã thêm: một ảnh FE gửi trong JSON, dùng chung cho mọi API có ảnh. data là nội dung file mã hoá Base64
public class ImageRequestDto {
    private String fileName;
    private String contentType;
    private String data;

    public String getFileName() {
        return fileName;
    }
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getData() {
        return data;
    }
    public void setData(String data) {
        this.data = data;
    }
}
