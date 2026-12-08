package com.src.Dto.Response.Report;

import java.math.BigDecimal;

// Số tổng của cả kỳ
public class ReportSummaryDto {
    private BigDecimal revenue;
    private BigDecimal cost;
    private BigDecimal profit;
    private long orderCount;
    private BigDecimal cashRevenue;
    private BigDecimal transferRevenue;
    private BigDecimal importAmount;
    private BigDecimal stockValue;

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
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

    public BigDecimal getCashRevenue() {
        return cashRevenue;
    }

    public void setCashRevenue(BigDecimal cashRevenue) {
        this.cashRevenue = cashRevenue;
    }

    public BigDecimal getTransferRevenue() {
        return transferRevenue;
    }

    public void setTransferRevenue(BigDecimal transferRevenue) {
        this.transferRevenue = transferRevenue;
    }

    public BigDecimal getImportAmount() {
        return importAmount;
    }

    public void setImportAmount(BigDecimal importAmount) {
        this.importAmount = importAmount;
    }

    public BigDecimal getStockValue() {
        return stockValue;
    }

    public void setStockValue(BigDecimal stockValue) {
        this.stockValue = stockValue;
    }
}
