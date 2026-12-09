package com.src.Entity;

import org.hibernate.annotations.ColumnDefault;
import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

// Chi tiết đơn hàng bán ra, lưu ở bảng sales.order_items
@Entity
@Table(name = "order_items", schema = DbSchemas.SALES)
@Check(constraints = "quantity > 0 AND unitPrice > 0") // Số lượng và đơn giá bán phải dương
public class OrderItem extends BaseEntity {

    // Dòng này thuộc đơn hàng nào; xoá đơn hàng thì xoá luôn các dòng chi tiết (CASCADE)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orderId", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Order order;

    // Mặt hàng được bán; không cascade để CSDL chặn xoá sản phẩm đã phát sinh đơn hàng
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "productId", nullable = false)
    private Product product;

    // Tên sản phẩm tại thời điểm đặt hàng (khớp độ dài 200 với bảng products)
    @Column(nullable = false, length = 200)
    private String productName;

    // Số lượng sản phẩm trong dòng đơn hàng
    @Column(nullable = false)
    private int quantity;

    // Đơn giá bán tại thời điểm tạo đơn
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    // Giá niêm yết lúc bán, lớn hơn unitPrice khi đang giảm giá
    @ColumnDefault("0")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal originalPrice = BigDecimal.ZERO;

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    // Tổng giá vốn của số hàng trong dòng, ghi lúc thanh toán theo các lô đã xuất
    @ColumnDefault("0")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal costAmount = BigDecimal.ZERO;

    public BigDecimal getCostAmount() {
        return costAmount;
    }

    public void setCostAmount(BigDecimal costAmount) {
        this.costAmount = costAmount;
    }
}
