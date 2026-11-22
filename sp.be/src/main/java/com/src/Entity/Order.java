package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.Check;
import com.src.Entity.OrderEnums.OrderStatus;
import com.src.Entity.OrderEnums.PaymentMethod;

// Đơn hàng bán ra, lưu ở bảng sales.orders
@Entity
@Table(name = "orders", schema = DbSchemas.SALES)
@Check(constraints = "totalAmount >= 0") // Tổng tiền đơn hàng không âm
public class Order extends BaseEntity {

    // Mã đơn hàng duy nhất
    @Column(nullable = false, unique = true, length = 30)
    private String code;

    // Trạng thái hiện tại của đơn hàng
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    // Phương thức thanh toán của đơn hàng
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PaymentMethod paymentMethod;

    // Tổng giá trị thanh toán của đơn hàng
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    // Người tạo đơn hàng (kế thừa audit từ BaseEntity nếu có, giữ rõ quan hệ nếu bảng có cột createdById)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "createdById", nullable = false)
    private User createdBy;

    // Thời điểm đơn hàng được thanh toán
    @Column
    private LocalDateTime paidAt;

    // Thời điểm đơn hàng bị huỷ
    @Column
    private LocalDateTime cancelledAt;

    // Lý do huỷ đơn hàng
    @Column(length = 255)
    private String cancelReason;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }
}