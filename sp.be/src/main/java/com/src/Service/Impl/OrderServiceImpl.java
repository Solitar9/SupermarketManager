package com.src.Service.Impl;

import com.src.Shared.HttpRequest.File.FileResponse;
import com.src.Util.InvoicePdf;
import com.src.Dto.Response.Payment.GetPaymentStatusResponseDto;
import com.src.External.Payment.Interface.PaymentGateway;
import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.OrderItemRepository;
import com.src.DbContext.Repository.Impl.OrderRepository;
import com.src.DbContext.Repository.Impl.PaymentRepository;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.DbContext.Repository.Impl.UserRepository;
import com.src.Dto.Request.Order.CancelOrderRequestDto;
import com.src.Dto.Request.Order.CreateOrderItemRequestDto;
import com.src.Dto.Request.Order.CreateOrderRequestDto;
import com.src.Dto.Request.Order.GetPagingOrderRequestDto;
import com.src.Dto.Request.Order.PayOrderRequestDto;
import com.src.Dto.Response.Order.GetOrderDetailResponseDto;
import com.src.Dto.Response.Order.GetOrderItemResponseDto;
import com.src.Dto.Response.Order.GetOrderResponseDto;
import com.src.Dto.Response.Payment.GetPaymentResponseDto;
import com.src.Entity.Order;
import com.src.Entity.OrderItem;
import com.src.Entity.Payment;
import com.src.Entity.Product;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.OrderService;
import com.src.Service.Interface.StockLotService;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.Constant.OrderStatus;
import com.src.Shared.Constant.PaymentMethod;
import com.src.Shared.Constant.PaymentStatus;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Shared.HttpRequest.BaseRequest.DateRange;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import com.src.Shared.HttpRequest.Error.ErrorMessages;
import com.src.Shared.Price.PriceCalculator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OrderServiceImpl extends BaseService implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockLotService stockLotService;
    private final PaymentGateway paymentGateway;

    public OrderServiceImpl(SpDbContext db, OrderRepository orderRepository, OrderItemRepository orderItemRepository, PaymentRepository paymentRepository,
                            ProductRepository productRepository, UserRepository userRepository, StockLotService stockLotService,
                            PaymentGateway paymentGateway) {
        super(db);
        this.paymentGateway = paymentGateway;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.stockLotService = stockLotService;
    }

    // Kiểm tra bộ lọc -> lấy danh sách và tổng số
    @Override
    public BaseResponsePagingDto<GetOrderResponseDto> findPaging(GetPagingOrderRequestDto dto) {
        logger.info("findPaging, keyword=" + dto.getKeyword() + ", status=" + dto.getStatus());
        DateRange range = DateRange.parse(dto.getFromDate(), dto.getToDate());
        OrderStatus status;
        try {
            status = isBlank(dto.getStatus()) ? null : OrderStatus.valueOf(dto.getStatus());
        } catch (IllegalArgumentException e) {
            throw new UserFriendlyException(ErrorCodes.ORDER_STATUS_INVALID);
        }

        return db.inTransaction(() -> {
            BaseResponsePagingDto<GetOrderResponseDto> result = new BaseResponsePagingDto<>();
            result.setItems(orderRepository.findPaging(dto, status, range).stream().map(order -> {
                GetOrderResponseDto response = mapper.map(order, GetOrderResponseDto.class);
                if (order.getCreatedBy() != null) {
                    response.setCreatedByName(order.getCreatedBy().getFullName());
                }
                return response;
            }).toList());
            result.setTotalItems((int) orderRepository.countPaging(dto, status, range));
            return result;
        });
    }

    // Đơn + dòng hàng (tên, giá chụp lúc bán) + các lần thanh toán
    @Override
    public GetOrderDetailResponseDto findById(Long id) {
        logger.info("findById, id=" + id);

        return db.inTransaction(() -> {
            Order order = orderRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy đơn hàng"));

            GetOrderDetailResponseDto response = mapper.map(order, GetOrderDetailResponseDto.class);
            if (order.getCreatedBy() != null) {
                response.setCreatedById(order.getCreatedBy().getId());
                response.setCreatedByName(order.getCreatedBy().getFullName());
            }
            response.setItems(orderRepository.findItemsByOrderId(id).stream().map(item -> {
                GetOrderItemResponseDto line = new GetOrderItemResponseDto();
                line.setId(item.getId());
                line.setProductId(item.getProduct().getId());
                line.setProductCode(item.getProduct().getCode());
                line.setProductName(item.getProductName());
                line.setUnit(item.getProduct().getUnit());
                line.setQuantity(item.getQuantity());
                line.setOriginalPrice(item.getOriginalPrice());
                line.setUnitPrice(item.getUnitPrice());
                line.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                return line;
            }).toList());
            response.setPayments(orderRepository.findPaymentsByOrderId(id).stream().map(payment -> {
                GetPaymentResponseDto line = mapper.map(payment, GetPaymentResponseDto.class);
                if (payment.getMethod() == PaymentMethod.SEPAY) {
                    line.setTransferContent(AppConstants.TRANSFER_CODE_PREFIX + String.format("%08d", payment.getProviderOrderCode()));
                }
                return line;
            }).toList());
            return response;
        });
    }

    // Lấy chi tiết đơn đã thanh toán rồi dựng PDF
    @Override
    public FileResponse exportInvoice(Long id) {
        logger.info("exportInvoice, id=" + id);
        GetOrderDetailResponseDto order = findById(id);
        if (!OrderStatus.PAID.name().equals(order.getStatus())) {
            throw new UserFriendlyException(ErrorCodes.ORDER_NOT_PAID);
        }
        return new FileResponse(InvoicePdf.build(order), "application/pdf", "hoa-don-" + order.getCode() + ".pdf");
    }

    // Kiểm tra từng dòng -> chụp tên, giá sau giảm -> tính tổng -> lưu đơn PENDING
    @Override
    public GetOrderDetailResponseDto create(Long userId, CreateOrderRequestDto dto) {
        logger.info("create order, userId=" + userId);

        if (dto == null || dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new UserFriendlyException(ErrorCodes.ORDER_ITEMS_REQUIRED);
        }
        Set<Long> productIds = new HashSet<>();
        for (CreateOrderItemRequestDto item : dto.getItems()) {
            if (item == null || item.getProductId() == null || item.getQuantity() <= 0) {
                throw new UserFriendlyException(ErrorCodes.ORDER_ITEM_INVALID);
            }
            if (!productIds.add(item.getProductId())) {
                throw new UserFriendlyException(ErrorCodes.ORDER_PRODUCT_DUPLICATED);
            }
        }

        return db.inTransaction(() -> {
            List<OrderItem> items = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            for (CreateOrderItemRequestDto line : dto.getItems()) {
                Product product = productRepository.findById(line.getProductId())
                        .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy mặt hàng"));
                if (!product.isActive()) {
                    throw new UserFriendlyException(ErrorCodes.ORDER_PRODUCT_INACTIVE);
                }
                if (product.getStockQuantity() < line.getQuantity()) {
                    throw new UserFriendlyException(ErrorCodes.ORDER_OUT_OF_STOCK,
                            ErrorMessages.getMessage(ErrorCodes.ORDER_OUT_OF_STOCK) + ": " + product.getName());
                }
                OrderItem item = new OrderItem();
                item.setProduct(product);
                item.setProductName(product.getName());
                item.setQuantity(line.getQuantity());
                item.setOriginalPrice(product.getPrice());
                item.setUnitPrice(PriceCalculator.salePrice(product.getPrice(), product.getDiscountPercent()));
                items.add(item);
                total = total.add(item.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
            }

            // Mã do hệ thống sinh, vd DH20261207-001
            String prefix = AppConstants.ORDER_CODE_PREFIX + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
            Order order = new Order();
            order.setCode(prefix + String.format("%03d", orderRepository.countByCodePrefix(prefix) + 1));
            order.setStatus(OrderStatus.PENDING);
            order.setTotalAmount(total);
            order.setCreatedBy(userRepository.findById(userId).orElseThrow(() -> new UserFriendlyException(ErrorCodes.UNAUTHORIZED)));
            orderRepository.save(order);
            for (OrderItem item : items) {
                item.setOrder(order);
                orderItemRepository.save(item);
            }
            return findById(order.getId());
        });
    }

    // Chỉ huỷ đơn PENDING, lần thanh toán đang chờ chuyển FAILED
    @Override
    public GetOrderDetailResponseDto cancel(Long id, CancelOrderRequestDto dto) {
        String reason = dto == null || isBlank(dto.getReason()) ? "Huỷ tại quầy" : dto.getReason().trim();
        if (reason.length() > 255) {
            throw new UserFriendlyException(ErrorCodes.ORDER_CANCEL_REASON_TOO_LONG);
        }
        logger.info("cancel order, id=" + id);

        return db.inTransaction(() -> {
            Order order = orderRepository.findByIdForUpdate(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy đơn hàng"));
            if (order.getStatus() != OrderStatus.PENDING) {
                throw new UserFriendlyException(ErrorCodes.ORDER_NOT_PENDING);
            }
            order.setStatus(OrderStatus.CANCELLED);
            order.setCancelledAt(LocalDateTime.now());
            order.setCancelReason(reason);
            orderRepository.findPaymentsByOrderId(id).stream()
                    .filter(payment -> payment.getStatus() == PaymentStatus.PENDING)
                    .forEach(payment -> payment.setStatus(PaymentStatus.FAILED));
            return findById(id);
        });
    }

    // Tiền mặt thì hoàn tất ngay, chuyển khoản thì tạo QR
    @Override
    public GetOrderDetailResponseDto pay(Long userId, Long id, PayOrderRequestDto dto) {
        String method = dto == null ? null : dto.getMethod();
        if (!PaymentMethod.CASH.name().equals(method) && !PaymentMethod.SEPAY.name().equals(method)) {
            throw new UserFriendlyException(ErrorCodes.PAYMENT_METHOD_UNSUPPORTED);
        }
        boolean cash = PaymentMethod.CASH.name().equals(method);
        if (!cash && !paymentGateway.isConfigured()) {
            throw new UserFriendlyException(ErrorCodes.PAYMENT_GATEWAY_NOT_CONFIGURED);
        }
        logger.info("pay order, id=" + id + ", method=" + method);

        return db.inTransaction(() -> {
            Order order = orderRepository.findByIdForUpdate(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy đơn hàng"));
            if (order.getStatus() != OrderStatus.PENDING) {
                throw new UserFriendlyException(ErrorCodes.ORDER_NOT_PENDING);
            }
            LocalDateTime now = LocalDateTime.now();
            List<Payment> waiting = orderRepository.findPaymentsByOrderId(id).stream()
                    .filter(payment -> payment.getStatus() == PaymentStatus.PENDING)
                    .toList();
            // Bấm chuyển khoản lại khi QR còn hạn thì dùng lại QR đó
            if (!cash && waiting.stream().anyMatch(payment -> payment.getExpiredAt().isAfter(now))) {
                return findById(id);
            }

            Payment payment = new Payment();
            payment.setOrder(order);
            payment.setAmount(order.getTotalAmount());
            payment.setRequestedAt(now);
            payment.setCreatedBy(userRepository.findById(userId).orElseThrow(() -> new UserFriendlyException(ErrorCodes.UNAUTHORIZED)));

            if (cash) {
                BigDecimal received = dto.getReceivedAmount();
                if (received == null || received.compareTo(order.getTotalAmount()) < 0) {
                    throw new UserFriendlyException(ErrorCodes.PAYMENT_CASH_NOT_ENOUGH);
                }
                String missing = takeStock(order.getId());
                if (missing != null) {
                    throw new UserFriendlyException(ErrorCodes.ORDER_OUT_OF_STOCK,
                            ErrorMessages.getMessage(ErrorCodes.ORDER_OUT_OF_STOCK) + ": " + missing);
                }
                // Khách đổi từ chuyển khoản sang tiền mặt
                waiting.forEach(old -> old.setStatus(PaymentStatus.FAILED));
                payment.setMethod(PaymentMethod.CASH);
                payment.setStatus(PaymentStatus.SUCCESS);
                payment.setReceivedAmount(received);
                payment.setChangeAmount(received.subtract(order.getTotalAmount()));
                payment.setPaidAt(now);
                paymentRepository.save(payment);

                order.setStatus(OrderStatus.PAID);
                order.setPaymentMethod(PaymentMethod.CASH);
                order.setPaidAt(now);
            } else {
                for (OrderItem item : orderRepository.findItemsByOrderId(id)) {
                    if (item.getProduct().getStockQuantity() < item.getQuantity()) {
                        throw new UserFriendlyException(ErrorCodes.ORDER_OUT_OF_STOCK,
                                ErrorMessages.getMessage(ErrorCodes.ORDER_OUT_OF_STOCK) + ": " + item.getProductName());
                    }
                }
                payment.setMethod(PaymentMethod.SEPAY);
                payment.setStatus(PaymentStatus.PENDING);
                payment.setExpiredAt(now.plusMinutes(AppConstants.TRANSFER_EXPIRE_MINUTES));
                paymentRepository.save(payment);
                payment.setProviderOrderCode(payment.getId());
                payment.setQrCode(paymentGateway.createQrUrl(
                        AppConstants.TRANSFER_CODE_PREFIX + String.format("%08d", payment.getId()), order.getTotalAmount()));
            }
            return findById(id);
        });
    }

    // Đọc lần chuyển khoản đang chờ -> hỏi cổng (ngoài transaction, không giữ khoá khi gọi mạng) -> khoá đơn và ghi nhận
    @Override
    public GetPaymentStatusResponseDto checkPayment(Long id) {
        Payment waiting = db.inTransaction(() -> {
            if (orderRepository.findById(id).isEmpty()) {
                throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy đơn hàng");
            }
            return orderRepository.findPaymentsByOrderId(id).stream()
                    .filter(payment -> payment.getMethod() == PaymentMethod.SEPAY && payment.getStatus() == PaymentStatus.PENDING)
                    .findFirst()
                    .orElse(null);
        });
        BigDecimal received = waiting == null ? BigDecimal.ZERO : paymentGateway.findReceivedAmount(
                AppConstants.TRANSFER_CODE_PREFIX + String.format("%08d", waiting.getProviderOrderCode()),
                waiting.getRequestedAt().minusMinutes(AppConstants.TRANSFER_CLOCK_SKEW_MINUTES),
                waiting.getExpiredAt());

        return db.inTransaction(() -> {
            Order order = orderRepository.findByIdForUpdate(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy đơn hàng"));
            List<Payment> payments = orderRepository.findPaymentsByOrderId(id);
            Payment payment = waiting == null
                    ? (payments.isEmpty() ? null : payments.getLast())
                    : payments.stream().filter(item -> item.getId().equals(waiting.getId())).findFirst().orElse(null);

            // Chỉ xử lý khi đơn và lần thanh toán còn chờ, nên hỏi nhiều lần không trừ kho 2 lần
            if (waiting != null && order.getStatus() == OrderStatus.PENDING && payment.getStatus() == PaymentStatus.PENDING) {
                LocalDateTime now = LocalDateTime.now();
                if (received.compareTo(payment.getAmount()) >= 0) {
                    payment.setStatus(PaymentStatus.SUCCESS);
                    payment.setReceivedAmount(received);
                    payment.setChangeAmount(received.subtract(payment.getAmount()));
                    payment.setPaidAt(now);
                    String missing = takeStock(id);
                    if (missing == null) {
                        order.setStatus(OrderStatus.PAID);
                        order.setPaymentMethod(PaymentMethod.SEPAY);
                        order.setPaidAt(now);
                    } else {
                        order.setStatus(OrderStatus.CANCELLED);
                        order.setCancelledAt(now);
                        order.setCancelReason("Đã nhận tiền nhưng hết hàng, cần hoàn tiền: " + missing);
                    }
                } else if (now.isAfter(payment.getExpiredAt())) {
                    payment.setStatus(PaymentStatus.EXPIRED);
                    payment.setReceivedAmount(received);
                    order.setStatus(OrderStatus.CANCELLED);
                    order.setCancelledAt(now);
                    order.setCancelReason(received.signum() > 0
                            ? "Quá hạn thanh toán, đã nhận " + received.toBigInteger() + "đ, cần hoàn tiền"
                            : "Quá hạn thanh toán");
                }
            }

            GetPaymentStatusResponseDto response = new GetPaymentStatusResponseDto();
            response.setOrderStatus(order.getStatus().name());
            response.setPaymentStatus(payment == null ? null : payment.getStatus().name());
            response.setAmount(order.getTotalAmount());
            response.setReceivedAmount(waiting != null ? received : payment == null ? null : payment.getReceivedAmount());
            response.setCancelReason(order.getCancelReason());
            return response;
        });
    }

    // Không có ai mở màn hình QR thì job này hoàn tất hoặc huỷ đơn quá hạn
    @Override
    public void expirePayments() {
        for (Long orderId : db.inTransaction(() -> paymentRepository.findExpiredOrderIds(LocalDateTime.now()))) {
            try {
                checkPayment(orderId);
            } catch (RuntimeException e) {
                // Cổng lỗi thì giữ nguyên, phút sau quét lại
                logger.warning("expirePayments, orderId=" + orderId + ": " + e.getMessage());
            }
        }
    }

    // Khoá từng mặt hàng, đủ hết thì trừ theo lô và ghi giá vốn. Thiếu thì không trừ gì, trả về tên mặt hàng thiếu.
    // Gọi bên trong transaction
    protected String takeStock(Long orderId) {
        List<OrderItem> items = orderRepository.findItemsByOrderId(orderId);
        List<Product> products = new ArrayList<>();
        for (OrderItem item : items) {
            Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy mặt hàng"));
            if (product.getStockQuantity() < item.getQuantity()) {
                return product.getName();
            }
            products.add(product);
        }
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            Product product = products.get(i);
            item.setCostAmount(stockLotService.consume(product.getId(), item.getQuantity()));
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
        }
        return null;
    }
}
