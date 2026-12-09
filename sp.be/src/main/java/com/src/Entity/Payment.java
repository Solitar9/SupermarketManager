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
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import com.src.Shared.Constant.PaymentMethod;
import com.src.Shared.Constant.PaymentStatus;

// Giao dịch thanh toán của đơn bán, lưu ở bảng sales.payments
@Entity
@Table(name = "payments", schema = DbSchemas.SALES)
@Check(constraints = "amount > 0") 
public class Payment extends BaseEntity {


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orderId", nullable = false)
    private Order order;

    // Phương thức thanh toán (dùng chung với OrderEnums.PaymentMethod
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod method;

    // Trạng thái giao dịch thanh toán (định nghĩa PaymentStatus trong constants/enums tương tự OrderEnums)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    // Số tiền của giao dịch thanh toán
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;

    // Mã đơn/giao dịch phía cổng thanh toán trả về (duy nhất)
    @Column(unique = true, length = 100,nullable = true)
    private Long providerOrderCode;

    // Đường dẫn trang thanh toán của cổng thanh toán
    @Column(length = 500, columnDefinition = "TEXT")
    private String checkoutUrl;

    // Chuỗi hoặc nội dung mã QR thanh toán
    @Column(columnDefinition = "TEXT")
    private String qrCode;

    // Thời điểm gửi yêu cầu thanh toán
    @Column
    private LocalDateTime requestedAt;

    // Thời điểm hết hạn thanh toán
    @Column
    private LocalDateTime expiredAt;

    // Thời điểm thanh toán thành công
    @Column
    private LocalDateTime paidAt;

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getProviderOrderCode() {
        return providerOrderCode;
    }

    public void setProviderOrderCode(Long providerOrderCode) {
        this.providerOrderCode = providerOrderCode;
    }

    public String getCheckoutUrl() {
        return checkoutUrl;
    }

    public void setCheckoutUrl(String checkoutUrl) {
        this.checkoutUrl = checkoutUrl;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getExpiredAt() {
        return expiredAt;
    }

    public void setExpiredAt(LocalDateTime expiredAt) {
        this.expiredAt = expiredAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    // Tiền khách đưa (thanh toán tiền mặt)
    @Column(precision = 15, scale = 2)
    private BigDecimal receivedAmount;

    public BigDecimal getReceivedAmount() {
        return receivedAmount;
    }

    public void setReceivedAmount(BigDecimal receivedAmount) {
        this.receivedAmount = receivedAmount;
    }

    // Tiền thối lại khách
    @Column(precision = 15, scale = 2)
    private BigDecimal changeAmount;

    public BigDecimal getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(BigDecimal changeAmount) {
        this.changeAmount = changeAmount;
    }
}
