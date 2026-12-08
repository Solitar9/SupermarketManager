package com.src.Util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.src.Dto.Response.Order.GetOrderDetailResponseDto;
import com.src.Dto.Response.Order.GetOrderItemResponseDto;
import com.src.Dto.Response.Payment.GetPaymentResponseDto;
import com.src.Shared.Config.AppConfig;
import com.src.Shared.Constant.PaymentMethod;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Dựng file PDF hoá đơn khổ A5 từ dữ liệu đơn đã thanh toán, không lưu file
public final class InvoicePdf {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private InvoicePdf() {
    }

    // Tên và địa chỉ cửa hàng lấy từ store.name, store.address (không bắt buộc)
    public static byte[] build(GetOrderDetailResponseDto order) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A5, 28, 28, 28, 28);
        PdfWriter.getInstance(document, out);
        document.open();

        BaseFont regular = loadFont("LiberationSans-Regular.ttf");
        Font text = new Font(regular, 10);
        Font small = new Font(regular, 8);
        Font bold = new Font(loadFont("LiberationSans-Bold.ttf"), 10);
        Font title = new Font(loadFont("LiberationSans-Bold.ttf"), 14);

        String storeName = AppConfig.getOptional("store.name");
        addLine(document, storeName.isEmpty() ? "CỬA HÀNG TẠP HOÁ" : storeName, bold, Element.ALIGN_CENTER);
        String address = AppConfig.getOptional("store.address");
        if (!address.isEmpty()) {
            addLine(document, address, small, Element.ALIGN_CENTER);
        }
        addLine(document, "HOÁ ĐƠN BÁN HÀNG", title, Element.ALIGN_CENTER);
        addLine(document, "Mã đơn: " + order.getCode(), text, Element.ALIGN_LEFT);
        addLine(document, "Thời gian: " + order.getPaidAt().format(TIME), text, Element.ALIGN_LEFT);
        addLine(document, "Người bán: " + (order.getCreatedByName() == null ? "" : order.getCreatedByName()), text, Element.ALIGN_LEFT);

        PdfPTable table = new PdfPTable(new float[]{4.6f, 1.6f, 2.1f, 2.4f});
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setHeaderRows(1);
        addCell(table, "Mặt hàng", bold, Element.ALIGN_LEFT, true);
        addCell(table, "SL", bold, Element.ALIGN_RIGHT, true);
        addCell(table, "Đơn giá", bold, Element.ALIGN_RIGHT, true);
        addCell(table, "Thành tiền", bold, Element.ALIGN_RIGHT, true);
        BigDecimal saved = BigDecimal.ZERO;
        for (GetOrderItemResponseDto item : order.getItems()) {
            addCell(table, item.getProductName(), text, Element.ALIGN_LEFT, true);
            addCell(table, item.getQuantity() + " " + item.getUnit(), text, Element.ALIGN_RIGHT, true);
            addCell(table, money(item.getUnitPrice()), text, Element.ALIGN_RIGHT, true);
            addCell(table, money(item.getTotalPrice()), text, Element.ALIGN_RIGHT, true);
            saved = saved.add(item.getOriginalPrice().subtract(item.getUnitPrice()).multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        document.add(table);

        PdfPTable summary = new PdfPTable(new float[]{1, 1});
        summary.setWidthPercentage(100);
        summary.setSpacingBefore(8);
        addCell(summary, "Tổng cộng", title, Element.ALIGN_LEFT, false);
        addCell(summary, money(order.getTotalAmount()) + " đ", title, Element.ALIGN_RIGHT, false);
        if (saved.signum() > 0) {
            addCell(summary, "Đã giảm", text, Element.ALIGN_LEFT, false);
            addCell(summary, money(saved) + " đ", text, Element.ALIGN_RIGHT, false);
        }
        for (GetPaymentResponseDto payment : order.getPayments()) {
            if (!"SUCCESS".equals(payment.getStatus())) {
                continue;
            }
            boolean cash = PaymentMethod.CASH.name().equals(payment.getMethod());
            addCell(summary, cash ? "Tiền khách đưa" : "Chuyển khoản " + payment.getTransferContent(), text, Element.ALIGN_LEFT, false);
            addCell(summary, money(payment.getReceivedAmount()) + " đ", text, Element.ALIGN_RIGHT, false);
            if (cash) {
                addCell(summary, "Tiền thối", text, Element.ALIGN_LEFT, false);
                addCell(summary, money(payment.getChangeAmount()) + " đ", text, Element.ALIGN_RIGHT, false);
            }
        }
        document.add(summary);

        addLine(document, "Cảm ơn quý khách!", text, Element.ALIGN_CENTER);
        document.close();
        return out.toByteArray();
    }

    // Số tiền kiểu Việt Nam, vd 12.000
    public static String money(BigDecimal amount) {
        return NumberFormat.getIntegerInstance(Locale.of("vi", "VN")).format(amount);
    }

    // Font nằm trong thư viện openpdf-fonts-extra, nhúng vào file để máy nào mở cũng đúng dấu
    public static BaseFont loadFont(String fileName) {
        try (InputStream in = InvoicePdf.class.getClassLoader().getResourceAsStream("liberation/" + fileName)) {
            if (in == null) {
                throw new IllegalStateException("Thiếu font " + fileName);
            }
            return BaseFont.createFont(fileName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, in.readAllBytes(), null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void addLine(Document document, String content, Font font, int align) {
        Paragraph paragraph = new Paragraph(content, font);
        paragraph.setAlignment(align);
        paragraph.setSpacingBefore(3);
        document.add(paragraph);
    }

    public static void addCell(PdfPTable table, String content, Font font, int align, boolean border) {
        PdfPCell cell = new PdfPCell(new Phrase(content, font));
        cell.setHorizontalAlignment(align);
        cell.setPadding(border ? 4 : 2);
        if (!border) {
            cell.setBorder(Rectangle.NO_BORDER);
        }
        table.addCell(cell);
    }
}
