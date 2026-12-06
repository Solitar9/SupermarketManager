package com.src.Dto.Request.Import;

import java.math.BigDecimal;
import java.util.List;

public class CreateImportReceiptRequestDto {

    private String code;
    private String supplierName;
    private String note;
    private List<CreateImportReceiptItemRequestDto> items;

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

    public List<CreateImportReceiptItemRequestDto> getItems() {
        return items;
    }
    public void setItems(List<CreateImportReceiptItemRequestDto> items) {
        this.items = items;
    }
}