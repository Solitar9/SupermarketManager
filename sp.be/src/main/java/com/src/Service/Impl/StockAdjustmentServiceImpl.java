package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.DbContext.Repository.Impl.StockAdjustmentRepository;
import com.src.DbContext.Repository.Impl.StockLotRepository;
import com.src.DbContext.Repository.Impl.UserRepository;
import com.src.Dto.Request.StockAdjustment.CreateStockAdjustmentRequestDto;
import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto;
import com.src.Dto.Response.StockAdjustment.GetStockAdjustmentResponseDto;
import com.src.Entity.Product;
import com.src.Entity.StockAdjustment;
import com.src.Entity.StockLot;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.StockAdjustmentService;
import com.src.Service.Interface.StockLotService;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.math.BigDecimal;

public class StockAdjustmentServiceImpl extends BaseService implements StockAdjustmentService {
    private final StockAdjustmentRepository stockAdjustmentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockLotRepository stockLotRepository;
    private final StockLotService stockLotService;

    public StockAdjustmentServiceImpl(SpDbContext db, StockAdjustmentRepository stockAdjustmentRepository, ProductRepository productRepository,
                                      UserRepository userRepository, StockLotRepository stockLotRepository, StockLotService stockLotService) {
        super(db);
        this.stockAdjustmentRepository = stockAdjustmentRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.stockLotRepository = stockLotRepository;
        this.stockLotService = stockLotService;
    }

    // Lấy danh sách + tổng số
    @Override
    public BaseResponsePagingDto<GetStockAdjustmentResponseDto> findPaging(GetPagingStockAdjustmentRequestDto dto) {
        logger.info("findPaging, productId=" + dto.getProductId() + ", keyword=" + dto.getKeyword());

        return db.inTransaction(() -> {
            BaseResponsePagingDto<GetStockAdjustmentResponseDto> result = new BaseResponsePagingDto<>();
            result.setItems(stockAdjustmentRepository.findPaging(dto).stream().map(this::toResponse).toList());
            result.setTotalItems((int) stockAdjustmentRepository.countPaging(dto));
            return result;
        });
    }

    // Khoá mặt hàng -> lấy tồn hiện tại làm số trước -> sửa lô theo chênh lệch -> lưu phiếu và tồn mới
    @Override
    public GetStockAdjustmentResponseDto create(Long userId, CreateStockAdjustmentRequestDto dto) {
        if (dto == null || dto.getProductId() == null || dto.getQuantityAfter() == null || isBlank(dto.getReason())) {
            throw new UserFriendlyException(ErrorCodes.ADJUSTMENT_FIELDS_REQUIRED);
        }
        String reason = dto.getReason().trim();
        if (reason.length() > 255) {
            throw new UserFriendlyException(ErrorCodes.ADJUSTMENT_REASON_TOO_LONG);
        }
        int after = dto.getQuantityAfter();
        if (after < 0) {
            throw new UserFriendlyException(ErrorCodes.ADJUSTMENT_QUANTITY_INVALID);
        }
        logger.info("create adjustment, productId=" + dto.getProductId() + ", quantityAfter=" + after);

        return db.inTransaction(() -> {
            Product product = productRepository.findByIdForUpdate(dto.getProductId())
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy mặt hàng"));
            int before = product.getStockQuantity();
            if (after == before) {
                throw new UserFriendlyException(ErrorCodes.ADJUSTMENT_UNCHANGED);
            }
            // Thiếu hàng thì trừ lô hạn gần nhất trước (gồm lô quá hạn), dư hàng thì thêm lô không hạn
            if (after < before) {
                stockLotService.consume(product.getId(), before - after);
            } else {
                BigDecimal price = stockLotRepository.findLatest(product.getId()).map(StockLot::getImportPrice).orElse(BigDecimal.ZERO);
                stockLotService.receive(product, after - before, price, null, null);
            }

            StockAdjustment adjustment = new StockAdjustment();
            adjustment.setProduct(product);
            adjustment.setQuantityBefore(before);
            adjustment.setQuantityAfter(after);
            adjustment.setReason(reason);
            adjustment.setCreatedBy(userRepository.findById(userId).orElseThrow(() -> new UserFriendlyException(ErrorCodes.UNAUTHORIZED)));
            stockAdjustmentRepository.save(adjustment);
            product.setStockQuantity(after);
            return toResponse(adjustment);
        });
    }

    // Đổi entity sang DTO kèm tên mặt hàng, người điều chỉnh. Gọi bên trong transaction
    protected GetStockAdjustmentResponseDto toResponse(StockAdjustment adjustment) {
        GetStockAdjustmentResponseDto response = mapper.map(adjustment, GetStockAdjustmentResponseDto.class);
        response.setProductId(adjustment.getProduct().getId());
        response.setProductCode(adjustment.getProduct().getCode());
        response.setProductName(adjustment.getProduct().getName());
        if (adjustment.getCreatedBy() != null) {
            response.setCreatedById(adjustment.getCreatedBy().getId());
            response.setCreatedByName(adjustment.getCreatedBy().getFullName());
        }
        return response;
    }
}
