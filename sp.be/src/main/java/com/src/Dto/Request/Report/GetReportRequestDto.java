package com.src.Dto.Request.Report;

// Khoảng ngày báo cáo, dạng yyyy-MM-dd, bỏ trống thì lấy tháng này
public class GetReportRequestDto {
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
