package com.src.Dto.Request.Dashboard;

// Khoảng ngày yyyy-MM-dd, bỏ trống là toàn bộ
public class GetProductMovementRequestDto {
    private String from;
    private String to;

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }
}
