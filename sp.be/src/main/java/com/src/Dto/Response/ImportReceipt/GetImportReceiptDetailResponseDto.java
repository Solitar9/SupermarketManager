package com.src.Dto.Response.ImportReceipt;

import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDateTime;

// Chi tiết phiếu nhập
public class GetImportReceiptDetailResponseDto {
    private Long id;
    private String code;
    private String supplierName;
    private String note;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private Long createdById;
    private String createdByName;
    private List<GetImportReceiptItemResponseDto> items = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public List<GetImportReceiptItemResponseDto> getItems() {
        return items;
    }

    public void setItems(List<GetImportReceiptItemResponseDto> items) {
        this.items = items;
    }
}
