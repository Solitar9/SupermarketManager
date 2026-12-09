package com.src.Dto.Request.Dashboard;

// Khoảng năm cần thống kê
public class GetYearlyRevenueRequestDto {
    private Integer from;
    private Integer to;

    public Integer getFrom() {
        return from;
    }

    public void setFrom(Integer from) {
        this.from = from;
    }

    public Integer getTo() {
        return to;
    }

    public void setTo(Integer to) {
        this.to = to;
    }
}
