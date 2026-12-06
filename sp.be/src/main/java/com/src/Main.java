package com.src;

import com.src.Controller.AuthController;
import com.src.Controller.Base.BaseController;
import com.src.Controller.CategoryController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Controller.Filter.CorsFilter;
import com.src.Controller.ImportReceiptController;
import com.src.Controller.ProductController;
import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Persistence.Seeder.UserSeeder;
import com.src.DbContext.Repository.Impl.*;
import com.src.Entity.ImportReceiptItem;
import com.src.External.Storage.Impl.MinioStorageService;
import com.src.External.Storage.Interface.StorageService;
import com.src.Service.Impl.AuthServiceImpl;
import com.src.Service.Impl.CategoryServiceImpl;
import com.src.Service.Impl.ImportReceiptServiceImpl;
import com.src.Service.Impl.ProductServiceImpl;
import com.src.Service.Interface.AuthService;
import com.src.Service.Interface.CategoryService;
import com.src.Service.Interface.ImportReceiptService;
import com.src.Service.Interface.ProductService;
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
        // Đã thêm: lưu file trên MinIO, service nào cần thì nhận StorageService qua constructor
        StorageService storageService = new MinioStorageService();
        //endregion

        //region Service
        // Xử lý nghiệp vụ
        AuthService authService = new AuthServiceImpl(db, userRepository, jwtProvider);
        CategoryService categoryService = new CategoryServiceImpl(db,categoryRepository );
        ProductService productService = new ProductServiceImpl(db, productRepository, productImageRepository, categoryRepository, storageService, importReceiptItemRepository, orderItemRepository, stockAdjustmentRepository);
        ImportReceiptService importReceiptService = new ImportReceiptServiceImpl(db, importReceiptRepository, importReceiptItemRepository, productRepository);
        //endregion

        //region Controller
        // Khai báo các API, thêm controller mới vào danh sách này
        List<BaseController> controllers = List.of(
                new AuthController(authService, authFilter),
                new CategoryController(categoryService,authFilter),
                new ProductController(productService, authFilter),
                new ImportReceiptController(importReceiptService, authFilter));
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

        //region Shutdown
        // Khi tắt app (Ctrl+C, nút Stop): chờ request đang chạy rồi đóng server và kết nối DB
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOG.info("Đang dừng Supermarket API...");
            server.stop(SHUTDOWN_DELAY_SECONDS);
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
