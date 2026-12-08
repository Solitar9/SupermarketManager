package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.ImportReceiptItemRepository;
import com.src.DbContext.Repository.Impl.ImportReceiptRepository;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.DbContext.Repository.Impl.UserRepository;
import com.src.Dto.Request.ImportReceipt.CreateImportReceiptItemRequestDto;
import com.src.Dto.Request.ImportReceipt.CreateImportReceiptRequestDto;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptDetailResponseDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptItemResponseDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptResponseDto;
import com.src.Entity.ImportReceipt;
import com.src.Entity.ImportReceiptItem;
import com.src.Entity.Product;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ImportReceiptService;
import com.src.Service.Interface.StockLotService;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Shared.HttpRequest.BaseRequest.DateRange;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class ImportReceiptServiceImpl extends BaseService implements ImportReceiptService {
    private final ImportReceiptRepository importReceiptRepository;
    private final ImportReceiptItemRepository importReceiptItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockLotService stockLotService;

    public ImportReceiptServiceImpl(SpDbContext db, ImportReceiptRepository importReceiptRepository, ImportReceiptItemRepository importReceiptItemRepository,
                                    ProductRepository productRepository, UserRepository userRepository, StockLotService stockLotService) {
        super(db);
        this.importReceiptRepository = importReceiptRepository;
        this.importReceiptItemRepository = importReceiptItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.stockLotService = stockLotService;
    }

    // Lọc khoảng ngày -> lấy danh sách và tổng số
    @Override
    public BaseResponsePagingDto<GetImportReceiptResponseDto> findPaging(GetPagingImportReceiptRequestDto dto) {
        logger.info("findPaging, keyword=" + dto.getKeyword() + ", fromDate=" + dto.getFromDate() + ", toDate=" + dto.getToDate());
        DateRange range = DateRange.parse(dto.getFromDate(), dto.getToDate());

        return db.inTransaction(() -> {
            BaseResponsePagingDto<GetImportReceiptResponseDto> result = new BaseResponsePagingDto<>();
            result.setItems(importReceiptRepository.findPaging(dto, range).stream().map(receipt -> {
                GetImportReceiptResponseDto response = mapper.map(receipt, GetImportReceiptResponseDto.class);
                if (receipt.getCreatedBy() != null) {
                    response.setCreatedById(receipt.getCreatedBy().getId());
                    response.setCreatedByName(receipt.getCreatedBy().getFullName());
                }
                return response;
            }).toList());
            result.setTotalItems((int) importReceiptRepository.countPaging(dto, range));
            return result;
        });
    }

    // Phiếu + các dòng, thành tiền = số lượng x giá nhập
    @Override
    public GetImportReceiptDetailResponseDto findById(Long id) {
        logger.info("findById, id=" + id);

        return db.inTransaction(() -> {
            ImportReceipt receipt = importReceiptRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy phiếu nhập"));

            GetImportReceiptDetailResponseDto response = mapper.map(receipt, GetImportReceiptDetailResponseDto.class);
            if (receipt.getCreatedBy() != null) {
                response.setCreatedById(receipt.getCreatedBy().getId());
                response.setCreatedByName(receipt.getCreatedBy().getFullName());
            }
            response.setItems(importReceiptRepository.findItemsByReceiptId(id).stream().map(item -> {
                GetImportReceiptItemResponseDto line = new GetImportReceiptItemResponseDto();
                line.setId(item.getId());
                line.setProductId(item.getProduct().getId());
                line.setProductCode(item.getProduct().getCode());
                line.setProductName(item.getProduct().getName());
                line.setUnit(item.getProduct().getUnit());
                line.setQuantity(item.getQuantity());
                line.setImportPrice(item.getImportPrice());
                line.setTotalPrice(item.getImportPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                line.setExpiryDate(item.getExpiryDate());
                return line;
            }).toList());
            return response;
        });
    }

    // Kiểm tra dữ liệu -> trong 1 transaction: lưu phiếu, từng dòng, thêm lô và cộng tồn kho
    @Override
    public GetImportReceiptDetailResponseDto create(Long userId, CreateImportReceiptRequestDto dto) {
        logger.info("create import receipt, userId=" + userId);

        if (dto == null || isBlank(dto.getSupplierName()) || dto.getSupplierName().trim().length() > 200) {
            throw new UserFriendlyException(ErrorCodes.IMPORT_SUPPLIER_INVALID);
        }
        if (dto.getNote() != null && dto.getNote().length() > 500) {
            throw new UserFriendlyException(ErrorCodes.IMPORT_NOTE_TOO_LONG);
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new UserFriendlyException(ErrorCodes.IMPORT_ITEMS_REQUIRED);
        }
        Map<Long, LocalDate> expiryDates = new HashMap<>(); // key là productId, đồng thời dùng phát hiện dòng trùng
        BigDecimal total = BigDecimal.ZERO;
        for (CreateImportReceiptItemRequestDto item : dto.getItems()) {
            if (item == null || item.getProductId() == null || item.getQuantity() <= 0
                    || item.getImportPrice() == null || item.getImportPrice().signum() < 0) {
                throw new UserFriendlyException(ErrorCodes.IMPORT_ITEM_INVALID);
            }
            if (expiryDates.containsKey(item.getProductId())) {
                throw new UserFriendlyException(ErrorCodes.IMPORT_PRODUCT_DUPLICATED);
            }
            try {
                expiryDates.put(item.getProductId(), isBlank(item.getExpiryDate()) ? null : LocalDate.parse(item.getExpiryDate()));
            } catch (DateTimeParseException e) {
                throw new UserFriendlyException(ErrorCodes.DATE_INVALID);
            }
            total = total.add(item.getImportPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        BigDecimal totalAmount = total;

        return db.inTransaction(() -> {
            // Mã do hệ thống sinh, vd PN20261207-001
            String prefix = AppConstants.IMPORT_CODE_PREFIX + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
            ImportReceipt receipt = new ImportReceipt();
            receipt.setCode(prefix + String.format("%03d", importReceiptRepository.countByCodePrefix(prefix) + 1));
            receipt.setSupplierName(dto.getSupplierName().trim());
            receipt.setNote(isBlank(dto.getNote()) ? null : dto.getNote().trim());
            receipt.setTotalAmount(totalAmount);
            receipt.setCreatedBy(userRepository.findById(userId).orElseThrow(() -> new UserFriendlyException(ErrorCodes.UNAUTHORIZED)));
            importReceiptRepository.save(receipt);

            // Khoá mặt hàng theo thứ tự id để 2 phiếu cùng lúc không chờ nhau vòng tròn
            for (CreateImportReceiptItemRequestDto line : dto.getItems().stream().sorted(Comparator.comparing(CreateImportReceiptItemRequestDto::getProductId)).toList()) {
                Product product = productRepository.findByIdForUpdate(line.getProductId())
                        .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy mặt hàng"));
                if (!product.isActive()) {
                    throw new UserFriendlyException(ErrorCodes.IMPORT_PRODUCT_INACTIVE);
                }
                ImportReceiptItem item = new ImportReceiptItem();
                item.setReceipt(receipt);
                item.setProduct(product);
                item.setQuantity(line.getQuantity());
                item.setImportPrice(line.getImportPrice());
                item.setExpiryDate(expiryDates.get(line.getProductId()));
                importReceiptItemRepository.save(item);

                stockLotService.receive(product, line.getQuantity(), line.getImportPrice(), item.getExpiryDate(), item);
                product.setStockQuantity(product.getStockQuantity() + line.getQuantity());
            }
            return findById(receipt.getId());
        });
    }
}
