package com.src.Service.Base;

import com.src.DbContext.Persistence.Db.SpDbContext;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.logging.Logger;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;

// Lớp cha của mọi service: db để mở transaction, logger, HttpClient, mapper và các hàm kiểm tra dùng chung
public abstract class BaseService {

    // HttpClient và ModelMapper an toàn khi dùng chung, tạo mới mỗi lần rất tốn tài nguyên
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static final ModelMapper MAPPER = new ModelMapper();

    static {
        // STRICT: chỉ map các field trùng tên hoàn toàn, tránh map nhầm field
        MAPPER.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
    }

    // Truy cập DB qua db.inTransaction(...) (có trả kết quả) hoặc db.runInTransaction(...) (không trả kết quả)
    protected final SpDbContext db;
    protected final Logger logger = Logger.getLogger(getClass().getName());
    protected final HttpClient httpClient = HTTP_CLIENT;
    protected final ModelMapper mapper = MAPPER;

    protected BaseService(SpDbContext db) {
        this.db = db;
    }

    // Kiểm tra chuỗi null hoặc chỉ toàn khoảng trắng, dùng khi validate dữ liệu đầu vào
    protected static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
