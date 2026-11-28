package com.hoandev.pinedrink.entity.dto.request.Category;

import com.hoandev.pinedrink.entity.enums.CategoryStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Dữ liệu yêu cầu đổi trạng thái danh mục sản phẩm. */
@Getter
@Setter
public class UpdateCategoryStatusRequest {

    @NotNull(message = "Status is required")
    private CategoryStatus status;
}
