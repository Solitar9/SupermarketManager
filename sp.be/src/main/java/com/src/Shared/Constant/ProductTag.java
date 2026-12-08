package com.src.Shared.Constant;

import com.src.Exception.UserFriendlyException;
import com.src.Shared.HttpRequest.Error.ErrorCodes;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

// Tag gắn thủ công cho mặt hàng
public enum ProductTag {
    BEST_SELLER,
    NEW,
    PROMOTION,
    FEATURED;

    // Đổi 1 chuỗi thành tag, không đúng tên thì báo lỗi
    public static ProductTag parse(String value) {
        for (ProductTag tag : values()) {
            if (tag.name().equals(value)) {
                return tag;
            }
        }
        throw new UserFriendlyException(ErrorCodes.PRODUCT_TAG_INVALID);
    }

    // Đổi danh sách chuỗi thành tập tag, null là không gắn tag nào
    public static Set<ProductTag> parseAll(List<String> values) {
        Set<ProductTag> tags = EnumSet.noneOf(ProductTag.class);
        if (values != null) {
            values.forEach(value -> tags.add(parse(value)));
        }
        return tags;
    }
}
