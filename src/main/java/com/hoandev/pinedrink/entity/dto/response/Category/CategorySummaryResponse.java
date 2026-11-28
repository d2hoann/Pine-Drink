package com.hoandev.pinedrink.entity.dto.response.Category;

import lombok.Builder;
import lombok.Data;

/** Dữ liệu rút gọn của danh mục sản phẩm dùng khi hiển thị danh sách. */
@Data
@Builder
public class CategorySummaryResponse {
    private String id;
    private String code;
    private String name;
    private String imageUrl;
    private int displayOrder;
    private String status;
}
