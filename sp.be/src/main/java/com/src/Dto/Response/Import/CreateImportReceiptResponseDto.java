package com.src.Dto.Response.Import;

import java.math.BigDecimal;
import java.util.List;

public class CreateImportReceiptResponseDto {
    private String code;
    private String supplierName;
    private String note;
    private BigDecimal totalAmount;
    private List<CreateImportReceiptItemResponseDto> items;

    public String getNote() {
        return note;
    }
    public void setNote(String note) {
        this.note = note;
    }

    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }

    public String getSupplierName() {
        return supplierName;
    }
    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<CreateImportReceiptItemResponseDto> getItems() {
        return items;
    }
    public void setItems(List<CreateImportReceiptItemResponseDto> items) {
        this.items = items;
    }
}
