package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.StockAdjustmentRepository;
import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto;
import com.src.Dto.Response.StockAdjustment.GetStockAdjustmentResponseDto;
import com.src.Entity.StockAdjustment;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.StockAdjustmentService;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import java.util.List;

public class StockAdjustmentServiceImpl extends BaseService implements StockAdjustmentService {

    private final StockAdjustmentRepository stockAdjustmentRepository;

    public StockAdjustmentServiceImpl(SpDbContext db, StockAdjustmentRepository stockAdjustmentRepository) {
        super(db);
        this.stockAdjustmentRepository = stockAdjustmentRepository;
    }

    // Lấy lịch sử điều chỉnh tồn kho: truy vấn danh sách + tổng số -> map thông tin mặt hàng và người điều chỉnh
    @Override
    public BaseResponsePagingDto<GetStockAdjustmentResponseDto> findPaging(GetPagingStockAdjustmentRequestDto dto) {
        logger.info("findPaging, pageNumber=" + dto.getPageNumber()
                + ", pageSize=" + dto.getPageSize()
                + ", productId=" + dto.getProductId()
                + ", keyword=" + dto.getKeyword());

        return db.inTransaction(() -> {
            List<StockAdjustment> items = stockAdjustmentRepository.findPaging(dto);

            BaseResponsePagingDto<GetStockAdjustmentResponseDto> result = new BaseResponsePagingDto<>();
            result.setItems(items.stream().map(sa -> {
                GetStockAdjustmentResponseDto response = mapper.map(sa, GetStockAdjustmentResponseDto.class);
                response.setProductId(sa.getProduct().getId());
                response.setProductCode(sa.getProduct().getCode());
                response.setProductName(sa.getProduct().getName());
                if (sa.getCreatedBy() != null) {
                    response.setCreatedById(sa.getCreatedBy().getId());
                    response.setCreatedByName(sa.getCreatedBy().getFullName());
                }
                response.setCreatedAt(sa.getCreatedAt() == null ? null : sa.getCreatedAt().toString());
                return response;
            }).toList());
            result.setTotalItems((int) stockAdjustmentRepository.countPaging(dto));
            return result;
        });
    }
}