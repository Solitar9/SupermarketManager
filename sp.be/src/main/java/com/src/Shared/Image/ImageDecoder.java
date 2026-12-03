package com.src.Shared.Image;

import com.src.Exception.UserFriendlyException;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import com.src.Shared.HttpRequest.File.FileRequest;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

// Đã thêm: kiểm tra và giải mã ảnh Base64, service nào nhận ảnh cũng gọi ImageDecoder.decode(...)
public final class ImageDecoder {

    private ImageDecoder() {
    }

    // Đổi danh sách ảnh thành file để tải lên kho, 1 ảnh sai là dừng. images = null thì trả danh sách rỗng
    public static List<FileRequest> decode(List<ImageRequestDto> images) {
        List<FileRequest> files = new ArrayList<>();
        if (images == null) {
            return files;
        }
        for (ImageRequestDto image : images) {
            if (image == null || image.getData() == null || image.getContentType() == null
                    || !AppConstants.IMAGE_EXTENSIONS.containsKey(image.getContentType())) {
                throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Chỉ nhận ảnh JPEG, PNG hoặc WEBP");
            }
            byte[] content;
            try {
                // FE có thể gửi dạng "data:image/png;base64,xxxx" nên chỉ lấy phần sau dấu phẩy
                content = Base64.getDecoder().decode(image.getData().substring(image.getData().indexOf(',') + 1));
            } catch (IllegalArgumentException e) {
                throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Dữ liệu ảnh không đúng định dạng Base64");
            }
            if (content.length == 0 || content.length > AppConstants.MAX_IMAGE_SIZE) {
                throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Ảnh không được rỗng và không quá 5 MB");
            }
            files.add(new FileRequest(image.getFileName(), image.getContentType(), content.length, new ByteArrayInputStream(content)));
        }
        return files;
    }
}
