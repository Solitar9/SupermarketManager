package com.src.Service.Interface;

import com.src.Dto.Request.Report.GetReportRequestDto;
import com.src.Dto.Response.Report.GetReportResponseDto;
import com.src.Shared.HttpRequest.File.FileResponse;

public interface ReportService {
    // Số liệu doanh thu, bán hàng, nhập hàng, tồn kho trong khoảng ngày
    GetReportResponseDto getReport(GetReportRequestDto dto);

    // Cùng số liệu đó dưới dạng file Excel
    FileResponse exportExcel(GetReportRequestDto dto);
}
