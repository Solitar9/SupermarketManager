package com.src.Dto.Request.Dashboard;

// Năm cần thống kê, bỏ trống là năm nay
public class GetMonthlyRevenueRequestDto {
    private Integer year;

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }
}
