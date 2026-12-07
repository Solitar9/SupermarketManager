package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.OrderRepository;
import com.src.Dto.Response.Order.GetOrderDetailResponseDto;
import com.src.Dto.Response.Order.GetOrderItemResponseDto;
import com.src.Dto.Response.Payment.GetPaymentResponseDto;
import com.src.Entity.Order;
import com.src.Entity.OrderItem;
import com.src.Entity.Payment;
import com.src.Entity.Product;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.OrderService;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.math.BigDecimal;
import java.util.List;

// Xử lý nghiệp vụ cho đơn hàng (chi tiết đơn, các dòng hàng và lịch sử thanh toán)
public class OrderServiceImpl extends BaseService implements OrderService {

    private final OrderRepository orderRepository;

    // Khởi tạo service với DB context và repository đơn hàng
    public OrderServiceImpl(SpDbContext db, OrderRepository orderRepository) {
        super(db);
        this.orderRepository = orderRepository;
    }

    // Chuyển đổi entity OrderItem sang DTO dòng chi tiết đơn hàng
    private GetOrderItemResponseDto toOrderItemResponse(OrderItem item) {
        GetOrderItemResponseDto dto = new GetOrderItemResponseDto();
        dto.setId(item.getId());

        Product product = item.getProduct();
        if (product != null) {
            dto.setProductId(product.getId());
            dto.setProductCode(product.getCode());
            dto.setUnit(product.getUnit());
        }

        // Ưu tiên tên sản phẩm snapshot lưu trên order_items, fallback sang catalog.products nếu null
        String productName = item.getProductName();
        if ((productName == null || productName.isBlank()) && product != null) {
            productName = product.getName();
        }
        dto.setProductName(productName);

        int quantity = item.getQuantity();
        BigDecimal unitPrice = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));

        dto.setQuantity(quantity);
        dto.setUnitPrice(unitPrice);
        dto.setTotalPrice(totalPrice);
        return dto;
    }

    // Chuyển đổi entity Payment sang DTO lịch sử thanh toán
    private GetPaymentResponseDto toPaymentResponse(Payment payment) {
        GetPaymentResponseDto dto = mapper.map(payment, GetPaymentResponseDto.class);
        if (payment.getOrder() != null) {
            dto.setOrderId(payment.getOrder().getId());
        }
        return dto;
    }

    // Lấy chi tiết đơn hàng kèm danh sách dòng hàng và lịch sử thanh toán
    @Override
    public GetOrderDetailResponseDto findById(Long id) {
        logger.info("findById, id=" + id);

        // Chặn sớm id không hợp lệ trước khi mở transaction DB
        if (id == null || id <= 0) {
            throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy đơn hàng");
        }

        return db.inTransaction(() -> {
            Order order = orderRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy đơn hàng"));

            GetOrderDetailResponseDto dto = mapper.map(order, GetOrderDetailResponseDto.class);
            if (order.getCreatedBy() != null) {
                dto.setCreatedBy(order.getCreatedBy().getId());
            }

            // Map danh sách dòng hàng thuộc đơn
            List<GetOrderItemResponseDto> items = orderRepository.findItemsByOrderId(id).stream()
                    .map(this::toOrderItemResponse)
                    .toList();
            dto.setItems(items);

            // Map lịch sử các lần thanh toán thuộc đơn
            List<GetPaymentResponseDto> payments = orderRepository.findPaymentsByOrderId(id).stream()
                    .map(this::toPaymentResponse)
                    .toList();
            dto.setPayments(payments);

            // Đảm bảo tổng tiền đơn luôn có giá trị nếu bản ghi chưa lưu sẵn totalAmount
            if (dto.getTotalAmount() == null) {
                BigDecimal calculatedTotal = items.stream()
                        .map(i -> i.getTotalPrice() != null ? i.getTotalPrice() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                dto.setTotalAmount(calculatedTotal);
            }

            return dto;
        });
    }
}