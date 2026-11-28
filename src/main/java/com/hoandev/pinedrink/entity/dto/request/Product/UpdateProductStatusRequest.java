package com.hoandev.pinedrink.entity.dto.request.Product;

import com.hoandev.pinedrink.entity.enums.ProductStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Dữ liệu yêu cầu đổi trạng thái sản phẩm. */
@Getter
@Setter
public class UpdateProductStatusRequest {

    @NotNull(message = "Status is required")
    private ProductStatus status;
}
