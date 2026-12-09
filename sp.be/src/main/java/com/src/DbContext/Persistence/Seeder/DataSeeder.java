package com.src.DbContext.Persistence.Seeder;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.Exception.UserFriendlyException;
import com.src.External.Storage.Interface.StorageService;
import com.src.Shared.Config.AppConfig;
import com.src.Shared.HttpRequest.File.FileRequest;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Statement;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.hibernate.Session;

// Nạp dữ liệu hàng hoá ban đầu (resources/seed) khi CSDL còn trống, để máy mới chạy là có hàng để thử
public class DataSeeder {

    private static final Logger LOG = Logger.getLogger(DataSeeder.class.getName());
    private static final String SCRIPT = "seed/data.sql";
    private static final String IMAGE_ROOT = "seed/images/";

    private final SpDbContext db;
    private final StorageService storageService;

    public DataSeeder(SpDbContext db, StorageService storageService) {
        this.db = db;
        this.storageService = storageService;
    }

    // Đã có danh mục thì bỏ qua. Chạy SQL rồi tải ảnh lên MinIO trong 1 transaction, lỗi thì lần chạy sau nạp lại.
    // Không muốn nạp thì đặt seed.enabled=false
    public void seed() {
        if ("false".equalsIgnoreCase(AppConfig.getOptional("seed.enabled"))) {
            return;
        }
        try {
            db.runInTransaction(() -> {
                if (db.entityManager().createQuery("SELECT COUNT(c) FROM Category c", Long.class).getSingleResult() > 0) {
                    return;
                }
                try (InputStream script = DataSeeder.class.getClassLoader().getResourceAsStream(SCRIPT)) {
                    if (script == null) {
                        return;
                    }
                    String sql = new String(script.readAllBytes(), StandardCharsets.UTF_8);
                    db.entityManager().unwrap(Session.class).doWork(connection -> {
                        try (Statement statement = connection.createStatement()) {
                            statement.execute(sql);
                        }
                    });

                    // Ảnh nằm trong seed/images theo đúng key mà SQL vừa ghi
                    List<String> keys = db.entityManager()
                            .createQuery("SELECT c.imageKey FROM Category c WHERE c.imageKey IS NOT NULL", String.class)
                            .getResultList();
                    List<String> productKeys = db.entityManager()
                            .createQuery("SELECT i.objectKey FROM ProductImage i", String.class)
                            .getResultList();
                    // Tải ảnh lỗi (vd máy sai giờ) thì dừng tải nhưng vẫn giữ dữ liệu, ảnh dùng bản đã có trên MinIO
                    try {
                        for (String key : java.util.stream.Stream.concat(keys.stream(), productKeys.stream()).toList()) {
                            try (InputStream image = DataSeeder.class.getClassLoader().getResourceAsStream(IMAGE_ROOT + key)) {
                                if (image == null) {
                                    LOG.warning("Thiếu ảnh mẫu: " + key);
                                    continue;
                                }
                                byte[] content = image.readAllBytes();
                                storageService.put(key, new FileRequest(key, "image/jpeg", content.length, new ByteArrayInputStream(content)));
                            }
                        }
                    } catch (UserFriendlyException e) {
                        LOG.warning("Không tải được ảnh mẫu lên MinIO, bỏ qua bước tải ảnh");
                    }
                    LOG.info("Đã nạp dữ liệu hàng hoá ban đầu");
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        } catch (RuntimeException e) {
            // Không chặn server khởi động, thường do MinIO chưa chạy
            LOG.log(Level.WARNING, "Không nạp được dữ liệu ban đầu", e);
        }
    }
}
