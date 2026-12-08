package com.src.Shared.Config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

// Đọc cấu hình từ application.properties.
// Nếu có biến môi trường cùng tên viết hoa (vd db.password -> DB_PASSWORD) thì ưu tiên biến môi trường
public final class AppConfig {

    private static final String CONFIG_FILE = "application.properties";
    private static final Properties PROPS = new Properties();

    // Đọc file cấu hình một lần khi class được nạp
    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException("Thiếu file " + CONFIG_FILE + " trong src/main/resources");
            }
            PROPS.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được " + CONFIG_FILE, e);
        }
    }

    private AppConfig() {
    }

    // Cấu hình không bắt buộc (vd tính năng chưa bật): thiếu thì trả về chuỗi rỗng
    public static String getOptional(String key) {
        String env = System.getenv(key.toUpperCase().replace('.', '_').replace('-', '_'));
        String value = env != null && !env.isBlank() ? env : PROPS.getProperty(key);
        return value == null ? "" : value.trim();
    }

    public static String get(String key) {
        String envKey = key.toUpperCase().replace('.', '_').replace('-', '_');
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String value = PROPS.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Thiếu cấu hình: " + key);
        }
        return value.trim();
    }
}
