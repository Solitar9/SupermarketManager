package com.src.Dto.Response.Dashboard;

import java.math.BigDecimal;

// DTO đại diện cho số liệu doanh thu của một năm trong khoảng thống kê
public class GetYearlyRevenueResponseDto {
    private Integer year; // Năm thống kê (ví dụ: 2024, 2025, 2026)
    private BigDecimal revenue; // Tổng doanh thu của năm
    private Long orderCount; // Số lượng đơn hàng trong năm

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }

    public Long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Long orderCount) {
        this.orderCount = orderCount;
    }
}