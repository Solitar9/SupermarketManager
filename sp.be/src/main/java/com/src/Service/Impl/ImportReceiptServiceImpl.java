package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.ImportReceiptRepository;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptDetailResponseDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptItemResponseDto;
import com.src.Entity.ImportReceipt;
import com.src.Entity.ImportReceiptItem;
import com.src.Entity.Product;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ImportReceiptService;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.math.BigDecimal;
import java.util.List;

// Xử lý nghiệp vụ cho phiếu nhập hàng
public class ImportReceiptServiceImpl extends BaseService implements ImportReceiptService {

    private final ImportReceiptRepository importReceiptRepository;

    // Khởi tạo service với DB context và repository phiếu nhập
    public ImportReceiptServiceImpl(SpDbContext db, ImportReceiptRepository importReceiptRepository) {
        super(db);
        this.importReceiptRepository = importReceiptRepository;
    }

    // Chuyển đổi entity ImportReceiptItem sang DTO dòng chi tiết phiếu nhập
    private GetImportReceiptItemResponseDto toItemResponse(ImportReceiptItem item) {
        GetImportReceiptItemResponseDto dto = new GetImportReceiptItemResponseDto();
        dto.setId(item.getId());

        Product product = item.getProduct();
        if (product != null) {
            dto.setProductId(product.getId());
            dto.setProductCode(product.getCode());
            dto.setProductName(product.getName());
            dto.setUnit(product.getUnit());
        }

        int quantity = item.getQuantity() != null ? item.getQuantity() : 0;
        BigDecimal importPrice = item.getImportPrice() != null ? item.getImportPrice() : BigDecimal.ZERO;
        BigDecimal totalPrice = importPrice.multiply(BigDecimal.valueOf(quantity));

        dto.setQuantity(quantity);
        dto.setImportPrice(importPrice);
        dto.setTotalPrice(totalPrice);
        return dto;
    }

    // Lấy chi tiết phiếu nhập kèm danh sách mặt hàng, số lượng, giá nhập và thành tiền
    @Override
    public GetImportReceiptDetailResponseDto findById(Long id) {
        logger.info("findById, id=" + id);

        // Chặn sớm id không hợp lệ trước khi mở transaction DB
        if (id == null || id <= 0) {
            throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy phiếu nhập");
        }

        return db.inTransaction(() -> {
            ImportReceipt receipt = importReceiptRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy phiếu nhập"));

            GetImportReceiptDetailResponseDto dto = mapper.map(receipt, GetImportReceiptDetailResponseDto.class);
            if (receipt.getCreatedBy() != null) {
                dto.setCreatedBy(receipt.getCreatedBy().getId());
            }

            List<GetImportReceiptItemResponseDto> items = importReceiptRepository.findItemsByReceiptId(id).stream()
                    .map(this::toItemResponse)
                    .toList();
            dto.setItems(items);

            // Đảm bảo tổng tiền phiếu luôn có giá trị nếu bản ghi chưa lưu sẵn totalAmount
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