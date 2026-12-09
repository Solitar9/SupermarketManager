package com.src;

import com.src.External.Payment.Impl.SepayGateway;
import com.src.External.Payment.Interface.PaymentGateway;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import com.src.Service.Impl.StockLotServiceImpl;
import com.src.Service.Interface.StockLotService;
import com.src.Controller.AuthController;
import com.src.Controller.Base.BaseController;
import com.src.Controller.CategoryController;
import com.src.Controller.DashboardController;
import com.src.Controller.ReportController;
import com.src.DbContext.Repository.Impl.ReportRepository;
import com.src.Service.Impl.ReportServiceImpl;
import com.src.Service.Interface.ReportService;
import com.src.Controller.Filter.AuthFilter;
import com.src.Controller.Filter.CorsFilter;
import com.src.Controller.ImportReceiptController;
import com.src.Controller.OrderController;
import com.src.Controller.ProductController;
import com.src.Controller.StockAdjustmentController;
import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Persistence.Seeder.DataSeeder;
import com.src.DbContext.Persistence.Seeder.UserSeeder;
import com.src.DbContext.Repository.Impl.*;
import com.src.External.Storage.Impl.MinioStorageService;
import com.src.External.Storage.Interface.StorageService;
import com.src.Service.Impl.AuthServiceImpl;
import com.src.Service.Impl.CategoryServiceImpl;
import com.src.Service.Impl.DashboardServiceImpl;
import com.src.Service.Impl.ImportReceiptServiceImpl;
import com.src.Service.Impl.OrderServiceImpl;
import com.src.Service.Impl.ProductServiceImpl;
import com.src.Service.Impl.StockAdjustmentServiceImpl;
import com.src.Service.Interface.AuthService;
import com.src.Service.Interface.CategoryService;
import com.src.Service.Interface.DashboardService;
import com.src.Service.Interface.ImportReceiptService;
import com.src.Service.Interface.OrderService;
import com.src.Service.Interface.ProductService;
import com.src.Service.Interface.StockAdjustmentService;
import com.src.Shared.Config.AppConfig;
import com.src.Shared.Config.LoggerConfig;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.Swagger.OpenApiConfig;
import com.src.Shared.Swagger.SwaggerHandler;
import com.src.Util.JwtProvider;
import com.sun.net.httpserver.HttpServer;
import io.swagger.v3.oas.models.OpenAPI;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());
    private static final int SHUTDOWN_DELAY_SECONDS = 2;

    // Main là nơi tạo mọi đối tượng của app theo thứ tự repository -> service -> controller,
    // đối tượng nào cần gì thì truyền vào qua constructor (dependency injection thủ công).
    // Mỗi thành phần nằm trong 1 region, bấm dấu +/- bên lề trái IntelliJ để mở/thu gọn
    public static void main(String[] args) throws IOException {
        //region Logger
        // In log ra System.out có màu (INFO xanh lá, WARNING vàng, SEVERE đỏ) thay vì toàn màu đỏ
        LoggerConfig.configure();
        //endregion

        //region Database
        // Kết nối PostgreSQL, Hibernate tự tạo/cập nhật bảng theo entity
        SpDbContext db = SpDbContext.getInstance();
        //endregion

        //region Repository
        // Truy vấn DB cho từng bảng
        UserRepository userRepository = new UserRepository(db);
        CategoryRepository categoryRepository = new CategoryRepository((db));
        ProductRepository productRepository = new ProductRepository(db);
        ProductImageRepository productImageRepository = new ProductImageRepository(db);
        ImportReceiptItemRepository importReceiptItemRepository = new ImportReceiptItemRepository(db);
        OrderItemRepository orderItemRepository = new OrderItemRepository(db);
        StockAdjustmentRepository stockAdjustmentRepository = new StockAdjustmentRepository(db);
        ImportReceiptRepository importReceiptRepository = new ImportReceiptRepository(db);
        OrderRepository orderRepository = new OrderRepository(db);
        DashboardRepository dashboardRepository = new DashboardRepository(db);
        ReportRepository reportRepository = new ReportRepository(db);
        PaymentRepository paymentRepository = new PaymentRepository(db);
        StockLotRepository stockLotRepository = new StockLotRepository(db);
        //endregion

        //region Seeder
        // Tạo sẵn tài khoản admin (lấy từ application.properties) nếu DB chưa có
        new UserSeeder(db, userRepository).seed(AppConfig.get("admin.username"), AppConfig.get("admin.password"));
        //endregion

        //region Security
        // JwtProvider tạo/kiểm tra token, AuthFilter đọc token trong header của request
        JwtProvider jwtProvider = new JwtProvider(AppConfig.get("jwt.secret"), AppConstants.JWT_TTL);
        AuthFilter authFilter = new AuthFilter(jwtProvider);
        // Cho phép FE ở các origin trong cors.allowed-origins gọi API
        CorsFilter corsFilter = new CorsFilter(AppConfig.get("cors.allowed-origins"));
        //endregion

        //region Storage
        // Lưu file trên MinIO, service nào cần thì nhận StorageService qua constructor
        StorageService storageService = new MinioStorageService();
        // DB còn trống thì nạp sẵn danh mục, mặt hàng, phiếu nhập và ảnh
        new DataSeeder(db, storageService).seed();
        //endregion

        //region Payment
        // Cổng nhận chuyển khoản, chưa cấu hình sepay.* thì app vẫn chạy, chỉ không tạo được QR
        PaymentGateway paymentGateway = new SepayGateway();
        //endregion

        //region Service
        // Xử lý nghiệp vụ
        AuthService authService = new AuthServiceImpl(db, userRepository, jwtProvider);
        CategoryService categoryService = new CategoryServiceImpl(db, categoryRepository, storageService);
        ProductService productService = new ProductServiceImpl(db, productRepository, productImageRepository, categoryRepository, storageService, importReceiptItemRepository, orderItemRepository, stockAdjustmentRepository, stockLotRepository);
        StockLotService stockLotService = new StockLotServiceImpl(db, stockLotRepository);
        ImportReceiptService importReceiptService = new ImportReceiptServiceImpl(db, importReceiptRepository, importReceiptItemRepository, productRepository, userRepository, stockLotService);
        StockAdjustmentService stockAdjustmentService = new StockAdjustmentServiceImpl(db, stockAdjustmentRepository, productRepository, userRepository, stockLotRepository, stockLotService);
        OrderService orderService = new OrderServiceImpl(db, orderRepository, orderItemRepository, paymentRepository, productRepository, userRepository, stockLotService, paymentGateway);
        DashboardService dashboardService = new DashboardServiceImpl(db, dashboardRepository, productRepository, stockLotRepository);
        ReportService reportService = new ReportServiceImpl(db, reportRepository, dashboardRepository, productRepository);
        //endregion

        //region Controller
        // Khai báo các API, thêm controller mới vào danh sách này
        List<BaseController> controllers = List.of(
                new AuthController(authService, authFilter),
                new CategoryController(categoryService,authFilter),
                new ProductController(productService, authFilter),
                new ImportReceiptController(importReceiptService, authFilter),
                new StockAdjustmentController(stockAdjustmentService, authFilter),
                new OrderController(orderService, authFilter),
                new DashboardController(dashboardService, authFilter),
                new ReportController(reportService, authFilter));
        //endregion

        //region HTTP server
        // Lắng nghe ở cổng server.port, mỗi request chạy trên 1 virtual thread (luồng nhẹ của Java 21+)
        int port = Integer.parseInt(AppConfig.get("server.port"));
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(executor);
        //endregion

        //region Route và Swagger
        // Gắn route của từng controller vào server (kèm filter CORS), đồng thời thêm vào tài liệu Swagger
        OpenAPI openApi = OpenApiConfig.create();
        for (BaseController controller : controllers) {
            controller.register(server, openApi).getFilters().add(corsFilter);
        }
        server.createContext(SwaggerHandler.BASE_PATH, new SwaggerHandler(openApi));
        //endregion

        //region Job
        // Mỗi phút xử lý các lần chuyển khoản quá hạn
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                orderService.expirePayments();
            } catch (RuntimeException e) {
                // Không để lỗi lọt ra ngoài, nếu không lịch chạy sẽ dừng hẳn
                LOG.warning("Lỗi quét thanh toán quá hạn: " + e.getMessage());
            }
        }, 1, 1, TimeUnit.MINUTES);
        //endregion

        //region Shutdown
        // Khi tắt app (Ctrl+C, nút Stop): chờ request đang chạy rồi đóng server và kết nối DB
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOG.info("Đang dừng Supermarket API...");
            server.stop(SHUTDOWN_DELAY_SECONDS);
            scheduler.shutdownNow();
            executor.close();
            db.shutdown();
        }));
        //endregion

        //region Start
        server.start();
        LOG.info("Supermarket API đang chạy tại http://localhost:" + port);
        LOG.info("Swagger: http://localhost:" + port + SwaggerHandler.BASE_PATH);
        //endregion
    }
}
