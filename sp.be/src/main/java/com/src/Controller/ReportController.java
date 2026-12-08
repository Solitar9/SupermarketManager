package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Dto.Request.Report.GetReportRequestDto;
import com.src.Controller.Filter.AuthFilter;
import com.src.Service.Interface.ReportService;

// Các API báo cáo thống kê, đường dẫn gốc /api/reports
public class ReportController extends BaseController {
    public ReportController(ReportService reportService, AuthFilter authFilter) {
        super("/reports", authFilter);

        // GET /api/reports?from=&to=: số liệu báo cáo trong khoảng ngày
        get("", true, GetReportRequestDto.class,
                exchange -> reportService.getReport(readQuery(exchange, GetReportRequestDto.class)));

        // GET /api/reports/excel?from=&to=: tải báo cáo dạng Excel
        get("/excel", true, GetReportRequestDto.class,
                exchange -> reportService.exportExcel(readQuery(exchange, GetReportRequestDto.class)));
    }
}
