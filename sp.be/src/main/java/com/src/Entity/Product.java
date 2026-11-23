package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;

// Một mặt hàng kinh doanh (mã, tên, danh mục, giá bán, tồn kho). Bảng catalog.products
@Entity
@Table(name = "products", schema = DbSchemas.CATALOG)
@Check(constraints = "price > 0") // đơn giá bán phải dương
@Check(constraints = "stockQuantity >= 0") // số lượng tồn kho không âm
@Check(constraints = "sortOrder >= 0) // số lượng nhập vào ko âm
public class Product extends BaseEntity {

    // Mã định danh duy nhất của mặt hàng (ví dụ: SKU hoặc mã vạch nội bộ)
    @Column(length = 50, nullable = false, unique = true)
    private String code;

    // Tên hiển thị của mặt hàng
    @Column(length = 200, nullable = false)
    private String name;

    // Danh mục chứa mặt hàng (trỏ tới catalog.categories).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoryId", nullable = false)
    private Categories category;

    // Đơn giá bán hiện tại (VND)
    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal price;

    // Đơn vị tính
    @Column(length = 20, nullable = false)
    private String unit;

    // Số lượng tồn kho hiện tại (chỉ thay đổi qua phiếu nhập, đơn đã thanh toán, phiếu điều chỉnh; API sửa mặt hàng không được sửa cột này)
    @Column(nullable = false)
    private int stockQuantity = 0;

    // Trạng thái kinh doanh (dùng để xoá mềm thay vì xoá cứng khỏi CSDL)
    @Column(nullable = false)
    private boolean active = true;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Categories getCategory() {
        return category;
    }

    public void setCategory(Categories category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}