package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.ImportReceiptRepository;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptDetailResponseDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptItemResponseDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptResponseDto;
import com.src.Entity.ImportReceipt;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ImportReceiptService;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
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
import java.util.List;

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

        int quantity = item.getQuantity();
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
     // Lấy danh sách phiếu nhập: kiểm tra khoảng ngày -> truy vấn danh sách + tổng số -> gắn thông tin người tạo
    @Override
    public BaseResponsePagingDto<GetImportReceiptResponseDto> findPaging(GetPagingImportReceiptRequestDto dto) {
        logger.info("findPaging, pageNumber=" + dto.getPageNumber()
                + ", pageSize=" + dto.getPageSize()
                + ", keyword=" + dto.getKeyword()
                + ", fromDate=" + dto.getFromDate()
                + ", toDate=" + dto.getToDate());

        LocalDateTime fromDate;
        LocalDateTime toDate;
        try {
            fromDate = isBlank(dto.getFromDate()) ? null : LocalDate.parse(dto.getFromDate()).atStartOfDay();
            toDate = isBlank(dto.getToDate()) ? null : LocalDate.parse(dto.getToDate()).plusDays(1).atStartOfDay();
        } catch (DateTimeParseException e) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Ngày lọc không đúng định dạng yyyy-MM-dd");
        }
        if (fromDate != null && toDate != null && !fromDate.isBefore(toDate)) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Ngày bắt đầu không được lớn hơn ngày kết thúc");
        }

        return db.inTransaction(() -> {
            List<ImportReceipt> receipts = importReceiptRepository.findPaging(dto, fromDate, toDate);

            BaseResponsePagingDto<GetImportReceiptResponseDto> result = new BaseResponsePagingDto<>();
            result.setItems(receipts.stream().map(r -> {
                GetImportReceiptResponseDto response = mapper.map(r, GetImportReceiptResponseDto.class);
                response.setCreatedAt(r.getCreatedAt() == null ? null : r.getCreatedAt().toString());
                if (r.getCreatedBy() != null) {
                    response.setCreatedById(r.getCreatedBy().getId());
                    response.setCreatedByName(r.getCreatedBy().getFullName());
                }
                return response;
            }).toList());
            result.setTotalItems((int) importReceiptRepository.countPaging(dto, fromDate, toDate));
            return result;
        });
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
