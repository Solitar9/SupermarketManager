package com.src.Dto.Response.Report;

import java.time.LocalDate;
import java.util.List;

// Toàn bộ số liệu báo cáo của một kỳ
public class GetReportResponseDto {
    private LocalDate from;
    private LocalDate to;
    private ReportSummaryDto summary;
    private List<ReportDayDto> days;
    private List<ReportProductDto> products;
    private List<ReportCategoryDto> categories;
    private List<ReportOrderDto> orders;
    private List<ReportImportDto> imports;
    private List<ReportStockDto> stocks;

    public LocalDate getFrom() {
        return from;
    }

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public LocalDate getTo() {
        return to;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }

    public ReportSummaryDto getSummary() {
        return summary;
    }

    public void setSummary(ReportSummaryDto summary) {
        this.summary = summary;
    }

    public List<ReportDayDto> getDays() {
        return days;
    }

    public void setDays(List<ReportDayDto> days) {
        this.days = days;
    }

    public List<ReportProductDto> getProducts() {
        return products;
    }

    public void setProducts(List<ReportProductDto> products) {
        this.products = products;
    }

    public List<ReportCategoryDto> getCategories() {
        return categories;
    }

    public void setCategories(List<ReportCategoryDto> categories) {
        this.categories = categories;
    }

    public List<ReportOrderDto> getOrders() {
        return orders;
    }

    public void setOrders(List<ReportOrderDto> orders) {
        this.orders = orders;
    }

    public List<ReportImportDto> getImports() {
        return imports;
    }

    public void setImports(List<ReportImportDto> imports) {
        this.imports = imports;
    }

    public List<ReportStockDto> getStocks() {
        return stocks;
    }

    public void setStocks(List<ReportStockDto> stocks) {
        this.stocks = stocks;
    }
}
