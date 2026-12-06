package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.ImportReceiptRepository;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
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

public class ImportReceiptServiceImpl extends BaseService implements ImportReceiptService {

    private final ImportReceiptRepository importReceiptRepository;

    public ImportReceiptServiceImpl(SpDbContext db, ImportReceiptRepository importReceiptRepository) {
        super(db);
        this.importReceiptRepository = importReceiptRepository;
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
}
