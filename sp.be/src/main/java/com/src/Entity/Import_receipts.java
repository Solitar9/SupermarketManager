package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Table;

@Entity
@Table(name = "import_receipts", schema = DbSchemas.INVENTORY)

public class Import_receipts extends BaseEntity {
    @Column(nullable = false, unique = true, length = 8)
    private String code;

    @Column(nullable = false)
    private String supplier_name;

    @Column(length = 300)
    private String note;

    @Column(nullable = false)
    private int total_amount;

    @Column(nullable = false)
    private long created_by;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getSupplier_name() {
        return supplier_name;
    }

    public void setSupplier_name(String supplier_name) {
        this.supplier_name = supplier_name;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getTotal_amount() {
        return total_amount;
    }

    public void setTotal_amount(int total_amount) {
        this.total_amount = total_amount;
    }

    public void setCreated_by(long created_by) {
        this.created_by = created_by;
    }

    public long getCreated_by() {
        return created_by;
    }
}
