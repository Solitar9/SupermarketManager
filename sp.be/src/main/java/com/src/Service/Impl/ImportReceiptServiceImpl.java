package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.ImportReceiptItemRepository;
import com.src.DbContext.Repository.Impl.ImportReceiptRepository;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.Dto.Request.Import.CreateImportReceiptItemRequestDto;
import com.src.Dto.Request.Import.CreateImportReceiptRequestDto;
import com.src.Dto.Response.Import.CreateImportReceiptItemResponseDto;
import com.src.Dto.Response.Import.CreateImportReceiptResponseDto;
import com.src.Entity.ImportReceipt;
import com.src.Entity.ImportReceiptItem;
import com.src.Entity.Product;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ImportReceiptService;
import com.src.Shared.HttpRequest.Error.ErrorCodes;

import java.math.BigDecimal;

public class ImportReceiptServiceImpl extends BaseService implements ImportReceiptService {
    private final ImportReceiptRepository importReceiptRepository;
    private final ImportReceiptItemRepository importReceiptItemRepository;
    private final ProductRepository productRepository;

    public ImportReceiptServiceImpl(SpDbContext db, ImportReceiptRepository importReceiptRepository, ImportReceiptItemRepository importReceiptItemRepository, ProductRepository productRepository) {
        super(db);
        this.importReceiptRepository = importReceiptRepository;
        this.importReceiptItemRepository = importReceiptItemRepository;
        this.productRepository = productRepository;
    }

    //Service tạo phiếu nhập
    @Override
    public CreateImportReceiptResponseDto CreateImportReceipt(CreateImportReceiptRequestDto receiptDto) {
        if(receiptDto.getCode() == null) {
            throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Mã hóa đơn không được để trống");
        }
        if(receiptDto.getSupplierName() == null) {
            throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Phải có thông tin nhà cung cấp");
        }

        ImportReceipt saved = db.inTransaction(() -> {
            if(importReceiptRepository.receiptExistedByCode(null ,receiptDto.getCode())) {
                throw new UserFriendlyException(ErrorCodes.SAME_NAME, "Mã định danh hóa đơn không được trùng");
            }
            ImportReceipt importReceipt = new ImportReceipt();
            importReceipt.setCode(receiptDto.getCode());
            importReceipt.setSupplierName(receiptDto.getSupplierName());
            importReceipt.setNote(receiptDto.getNote());
            for(CreateImportReceiptItemRequestDto itemDto : receiptDto.getItems()) {
                ImportReceiptItem itemSaved = db.inTransaction(() -> {
                    Product product = productRepository.findById(itemDto.getProductId())
                            .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy sản phẩm"));
                    if (importReceiptItemRepository.isProductIdExistInReceipt(product, importReceipt)) {
                        throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Dòng sản phẩm đã xuất hiện trong hóa đơn này");
                    }
                    if (product.isActive() == false) {
                        throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Mặt hàng nhập phải đang kinh doanh");
                    }
                    if (itemDto.getQuantity() <= 0) {
                        throw new UserFriendlyException(ErrorCodes.UNABLE_TO_UNDER_0, "Số lượng nhập phải lớn hơn 0");
                    }
                    if (itemDto.getImportPrice().compareTo(BigDecimal.ZERO) <= 0) {
                        throw new UserFriendlyException(ErrorCodes.UNABLE_TO_UNDER_0, "Giá nhập phải lớn hơn 0");
                    }
                    ImportReceiptItem item = new ImportReceiptItem();
                    item.setProduct(product);
                    item.setReceipt(importReceipt);
                    item.setImportPrice(itemDto.getImportPrice());
                    item.setQuantity(itemDto.getQuantity());
                    importReceipt.setTotalAmount(importReceipt.getTotalAmount()
                            .add(itemDto.getImportPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity()))));
                    importReceiptItemRepository.save(item);
                    return item;
                });
                mapper.map(itemSaved, CreateImportReceiptItemResponseDto.class);
            }
            return importReceipt;
        });
        importReceiptRepository.save(saved);
        return mapper.map(saved, CreateImportReceiptResponseDto.class);
    }
}
