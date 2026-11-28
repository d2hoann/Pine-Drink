package com.hoandev.pinedrink.entity.dto.response.Category;

import lombok.Builder;
import lombok.Data;

/** Thông tin danh mục sản phẩm dùng làm lựa chọn trên giao diện. */
@Data
@Builder
public class CategoryOptionResponse {
    private String id;
    private String code;
    private String name;
    private String imageUrl;
}
