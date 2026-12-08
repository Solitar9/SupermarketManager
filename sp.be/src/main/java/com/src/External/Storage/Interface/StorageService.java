package com.src.External.Storage.Interface;

import com.src.Shared.HttpRequest.File.FileRequest;
import java.util.List;

// Hợp đồng lưu trữ file. Service nghiệp vụ chỉ làm việc với interface này, không cần biết bên dưới là MinIO
public interface StorageService {

    // Lưu file vào thư mục folder (vd "products/SP001"), trả về key. CSDL chỉ lưu key này
    String upload(String folder, FileRequest file);

    // Lưu file đúng key cho trước, tạo bucket nếu chưa có (dùng khi nạp dữ liệu ban đầu)
    void put(String key, FileRequest file);

    // Tạo link xem file từ key. Link có hạn nên mỗi lần trả dữ liệu thì tạo mới, không lưu vào CSDL
    String getUrl(String key);

    // Xoá file theo key
    void delete(String key);

    // Lưu nhiều file. Key được thêm vào uploadedKeys ngay sau mỗi file, lỗi giữa chừng vẫn biết file nào cần dọn
    default void uploadAll(String folder, List<FileRequest> files, List<String> uploadedKeys) {
        for (FileRequest file : files) {
            uploadedKeys.add(upload(folder, file));
        }
    }

    // Xoá nhiều file
    default void deleteAll(List<String> keys) {
        keys.forEach(this::delete);
    }
}
