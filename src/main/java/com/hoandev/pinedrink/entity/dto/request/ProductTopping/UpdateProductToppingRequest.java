package com.hoandev.pinedrink.entity.dto.request.ProductTopping;

import com.hoandev.pinedrink.entity.enums.ProductToppingStatus;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/** Dữ liệu yêu cầu cập nhật topping áp dụng cho sản phẩm. */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProductToppingRequest {

    private Boolean isDefault;

    @Min(value = 1, message = "Max quantity must be greater than or equal to 1")
    private Integer maxQuantity;

    private ProductToppingStatus status;
}
