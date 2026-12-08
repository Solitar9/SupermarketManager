package com.src.Dto.Request.ImportReceipt;

import java.util.List;

// Phiếu nhập gửi lên, mã phiếu do hệ thống sinh
public class CreateImportReceiptRequestDto {
    private String supplierName;
    private String note;
    private List<CreateImportReceiptItemRequestDto> items;

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public List<CreateImportReceiptItemRequestDto> getItems() {
        return items;
    }

    public void setItems(List<CreateImportReceiptItemRequestDto> items) {
        this.items = items;
    }
}
