package com.src.Dto.Response.Dashboard;

import java.math.BigDecimal;

// DTO đại diện cho số liệu doanh thu của một năm trong khoảng thống kê[cite: 3]
public class GetYearlyRevenueResponseDto {
    private Integer year; // Năm thống kê (ví dụ: 2024, 2025, 2026)[cite: 3]
    private BigDecimal revenue; // Tổng doanh thu của năm[cite: 3]
    private Long orderCount; // Số lượng đơn hàng trong năm[cite: 2, 3]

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