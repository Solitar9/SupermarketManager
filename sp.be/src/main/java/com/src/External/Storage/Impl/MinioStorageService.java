package com.src.External.Storage.Impl;

import com.src.Exception.UserFriendlyException;
import com.src.External.Storage.Interface.StorageService;
import com.src.Shared.Config.AppConfig;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import com.src.Shared.HttpRequest.File.FileRequest;
import io.minio.BucketExistsArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.MakeBucketArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

// Cài đặt StorageService bằng MinIO (bucket tạo sẵn trên server). Chỉ class này biết đến thư viện MinIO
public class MinioStorageService implements StorageService {

    private static final Logger LOG = Logger.getLogger(MinioStorageService.class.getName());

    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final int MAX_FILE_NAME_LENGTH = 50;

    // Đóng gói: bên ngoài không đụng được vào client và bucket
    private final MinioClient client;
    private final String bucket;

    public MinioStorageService() {
        this.client = MinioClient.builder()
                .endpoint(AppConfig.get("minio.endpoint"))
                .credentials(AppConfig.get("minio.access-key"), AppConfig.get("minio.secret-key"))
                .build();
        this.bucket = AppConfig.get("minio.bucket");
    }

    @Override
    public String upload(String folder, FileRequest file) {
        // Tên file dễ tìm trên MinIO: thời gian_tên gốc không dấu_mã ngẫu nhiên, vd 20261203-215300_sua-tuoi_a1b2.jpg
        String originalName = file.getFileName() == null ? "" : file.getFileName().replaceFirst("\\.[^.]*$", "");
        String name = Normalizer.normalize(originalName.toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (name.isEmpty()) {
            name = "file";
        }
        if (name.length() > MAX_FILE_NAME_LENGTH) {
            name = name.substring(0, MAX_FILE_NAME_LENGTH);
        }
        // Mã ngẫu nhiên để 2 file cùng tên tải lên cùng lúc không ghi đè nhau
        String key = folder + "/" + LocalDateTime.now().format(FILE_TIME)
                + "_" + name
                + "_" + UUID.randomUUID().toString().substring(0, 4)
                + AppConstants.IMAGE_EXTENSIONS.getOrDefault(file.getContentType(), "");
        try {
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .stream(file.getContent(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
            return key;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "upload, key = " + key, e);
            throw new UserFriendlyException(ErrorCodes.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public void put(String key, FileRequest file) {
        try {
            boolean missing = false;
            try {
                missing = !client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            } catch (ErrorResponseException e) {
                // Khoá chỉ được đọc ghi file, không được xem bucket: coi như bucket đã có
                LOG.fine("Không kiểm tra được bucket: " + e.errorResponse().code());
            }
            if (missing) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .stream(file.getContent(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "put, key = " + key, e);
            throw new UserFriendlyException(ErrorCodes.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public String getUrl(String key) {
        try {
            return client.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucket)
                    .object(key)
                    .expiry((int) AppConstants.PRESIGNED_URL_TTL.toSeconds(), TimeUnit.SECONDS)
                    .build());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "getUrl, key = " + key, e);
            throw new UserFriendlyException(ErrorCodes.FILE_URL_FAILED);
        }
    }

    @Override
    public void delete(String key) {
        try {
            client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(key).build());
        } catch (Exception e) {
            // Không ném lỗi: file rác còn lại không ảnh hưởng người dùng, xem log để dọn sau
            LOG.log(Level.WARNING, "delete, key = " + key, e);
        }
    }
}
