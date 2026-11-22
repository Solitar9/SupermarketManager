package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

// Phiếu nhập kho, lưu ở schema inventory
@Entity
@Table(name = "import_receipts", schema = DbSchemas.INVENTORY)
//Class quản lý hóa đơn nhập hàng
public class ImportReceipt extends BaseEntity {

    //Mã hóa đơn
    @Column(nullable = false, unique = true, length = 30)
    private String code;

    //Nhà cung cấp
    @Column(name = "supplier_name", length = 200, nullable = false)
    private String supplierName;

    //Lưu ý (nếu có)
    @Column(columnDefinition = "TEXT", length = 500)
    private String note;

    //Tổng giá nhập
    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    // Getters và Setters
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

}