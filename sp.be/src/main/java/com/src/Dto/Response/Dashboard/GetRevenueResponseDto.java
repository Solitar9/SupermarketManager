package com.src.Dto.Response.Dashboard;

import java.math.BigDecimal;

// Doanh thu của một tháng hoặc một năm (period)
public class GetRevenueResponseDto {
    private int period;
    private BigDecimal revenue;
    private BigDecimal profit;
    private long orderCount;

    public int getPeriod() {
        return period;
    }

    public void setPeriod(int period) {
        this.period = period;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }

    public BigDecimal getProfit() {
        return profit;
    }

    public void setProfit(BigDecimal profit) {
        this.profit = profit;
    }

    public long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(long orderCount) {
        this.orderCount = orderCount;
    }
}
