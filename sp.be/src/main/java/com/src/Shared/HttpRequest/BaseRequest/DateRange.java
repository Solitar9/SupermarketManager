package com.src.Shared.HttpRequest.BaseRequest;

import com.src.Exception.UserFriendlyException;
import com.src.Shared.HttpRequest.Error.ErrorCodes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

// Khoảng ngày lọc: from tính cả, to không tính (đầu ngày kế tiếp). Đầu nào không gửi thì null
public record DateRange(LocalDateTime from, LocalDateTime to) {

    // Đọc 2 chuỗi yyyy-MM-dd, sai định dạng hoặc ngược thứ tự thì báo lỗi
    public static DateRange parse(String fromDate, String toDate) {
        LocalDateTime from;
        LocalDateTime to;
        try {
            from = fromDate == null || fromDate.isBlank() ? null : LocalDate.parse(fromDate).atStartOfDay();
            to = toDate == null || toDate.isBlank() ? null : LocalDate.parse(toDate).plusDays(1).atStartOfDay();
        } catch (DateTimeParseException e) {
            throw new UserFriendlyException(ErrorCodes.DATE_INVALID);
        }
        if (from != null && to != null && !from.isBefore(to)) {
            throw new UserFriendlyException(ErrorCodes.DATE_RANGE_INVALID);
        }
        return new DateRange(from, to);
    }
}
