package com.src.Util;

import com.src.Dto.Response.Report.GetReportResponseDto;
import com.src.Dto.Response.Report.ReportSummaryDto;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;

// Xuất báo cáo ra file Excel bằng thư viện fastexcel, mỗi bảng một sheet
public final class ReportExcel {

    private ReportExcel() {
    }

    // Tạo nội dung file .xlsx từ số liệu báo cáo
    public static byte[] create(GetReportResponseDto report) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (Workbook workbook = new Workbook(out, "SupermarketManager", "1.0")) {
            DateTimeFormatter date = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            ReportSummaryDto summary = report.getSummary();
            writeSheet(workbook, "Tổng quan",
                    "Báo cáo từ " + report.getFrom().format(date) + " đến " + report.getTo().format(date),
                    new String[]{"Chỉ tiêu", "Giá trị"},
                    List.of(new Object[]{"Doanh thu", summary.getRevenue()},
                            new Object[]{"Giá vốn", summary.getCost()},
                            new Object[]{"Lãi gộp", summary.getProfit()},
                            new Object[]{"Số đơn đã thanh toán", summary.getOrderCount()},
                            new Object[]{"Thu tiền mặt", summary.getCashRevenue()},
                            new Object[]{"Thu chuyển khoản", summary.getTransferRevenue()},
                            new Object[]{"Tiền nhập hàng trong kỳ", summary.getImportAmount()},
                            new Object[]{"Giá trị hàng đang tồn", summary.getStockValue()}));

            writeSheet(workbook, "Theo ngày", "Doanh thu theo ngày",
                    new String[]{"Ngày", "Số đơn", "Doanh thu", "Giá vốn", "Lãi gộp", "Tiền mặt", "Chuyển khoản"},
                    report.getDays().stream().map(row -> new Object[]{row.getDate(), row.getOrderCount(), row.getRevenue(),
                            row.getCost(), row.getProfit(), row.getCashRevenue(), row.getTransferRevenue()}).toList(),
                    1, 2, 3, 4, 5, 6);

            writeSheet(workbook, "Theo mặt hàng", "Hàng bán trong kỳ",
                    new String[]{"Mã", "Tên hàng", "Danh mục", "Đơn vị", "Số lượng", "Doanh thu", "Giá vốn", "Lãi gộp"},
                    report.getProducts().stream().map(row -> new Object[]{row.getProductCode(), row.getProductName(), row.getCategoryName(),
                            row.getUnit(), row.getQuantity(), row.getRevenue(), row.getCost(), row.getProfit()}).toList(),
                    4, 5, 6, 7);

            writeSheet(workbook, "Theo danh mục", "Doanh thu theo danh mục",
                    new String[]{"Danh mục", "Số lượng", "Doanh thu", "Giá vốn", "Lãi gộp"},
                    report.getCategories().stream().map(row -> new Object[]{row.getCategoryName(), row.getQuantity(),
                            row.getRevenue(), row.getCost(), row.getProfit()}).toList(),
                    1, 2, 3, 4);

            writeSheet(workbook, "Đơn hàng", "Đơn đã thanh toán",
                    new String[]{"Mã đơn", "Thời gian thu tiền", "Hình thức", "Số lượng", "Thành tiền", "Lãi gộp"},
                    report.getOrders().stream().map(row -> new Object[]{row.getCode(), row.getPaidAt(),
                            "CASH".equals(row.getPaymentMethod()) ? "Tiền mặt" : "Chuyển khoản",
                            row.getQuantity(), row.getRevenue(), row.getProfit()}).toList(),
                    3, 4, 5);

            writeSheet(workbook, "Nhập hàng", "Chi tiết nhập hàng",
                    new String[]{"Số phiếu", "Thời gian", "Nhà cung cấp", "Mã", "Tên hàng", "Đơn vị", "Số lượng", "Giá nhập", "Thành tiền", "Hạn dùng"},
                    report.getImports().stream().map(row -> new Object[]{row.getReceiptCode(), row.getImportedAt(), row.getSupplierName(),
                            row.getProductCode(), row.getProductName(), row.getUnit(), row.getQuantity(), row.getImportPrice(),
                            row.getAmount(), row.getExpiryDate()}).toList(),
                    6, 8);

            writeSheet(workbook, "Tồn kho", "Nhập - bán - tồn",
                    new String[]{"Mã", "Tên hàng", "Danh mục", "Đơn vị", "Nhập trong kỳ", "Bán trong kỳ", "Kiểm kê", "Tồn hiện tại", "Giá trị tồn"},
                    report.getStocks().stream().map(row -> new Object[]{row.getProductCode(), row.getProductName(), row.getCategoryName(),
                            row.getUnit(), row.getImported(), row.getSold(), row.getAdjusted(), row.getStockQuantity(), row.getStockValue()}).toList(),
                    4, 5, 6, 7, 8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toByteArray();
    }

    // Một sheet: dòng tiêu đề, dòng tên cột, dữ liệu và dòng tổng dùng công thức SUM cho các cột totalColumns
    public static void writeSheet(Workbook workbook, String name, String title, String[] headers, List<Object[]> rows, int... totalColumns) {
        Worksheet sheet = workbook.newWorksheet(name);
        sheet.value(0, 0, title);
        sheet.style(0, 0).bold().fontSize(14).set();
        for (int column = 0; column < headers.length; column++) {
            sheet.value(1, column, headers[column]);
            sheet.style(1, column).bold().fillColor("DDEBF7").set();
            sheet.width(column, column == 1 || column == 4 && headers.length > 9 ? 32 : 18);
        }
        sheet.freezePane(0, 2);

        int line = 2;
        for (Object[] row : rows) {
            for (int column = 0; column < row.length; column++) {
                Object value = row[column];
                if (value instanceof Number number) {
                    sheet.value(line, column, number);
                    sheet.style(line, column).format("#,##0").set();
                } else if (value instanceof LocalDate day) {
                    sheet.value(line, column, day);
                    sheet.style(line, column).format("dd/mm/yyyy").set();
                } else if (value instanceof LocalDateTime time) {
                    sheet.value(line, column, time);
                    sheet.style(line, column).format("dd/mm/yyyy hh:mm").set();
                } else if (value != null) {
                    sheet.value(line, column, value.toString());
                }
            }
            line++;
        }

        if (totalColumns.length > 0 && !rows.isEmpty()) {
            sheet.value(line, 0, "Tổng cộng");
            sheet.style(line, 0).bold().set();
            for (int column : totalColumns) {
                char letter = (char) ('A' + column);
                // Dòng Excel đếm từ 1 nên dữ liệu bắt đầu ở dòng 3
                sheet.formula(line, column, "SUM(" + letter + "3:" + letter + line + ")");
                sheet.style(line, column).bold().format("#,##0").set();
            }
        }
    }
}
