package com.hoandev.pinedrink.entity.dto.request.Order;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/** Dữ liệu yêu cầu hủy đơn hàng. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelOrderRequest {

    @NotBlank(message = "Cancel reason is required")
    private String reason;
}
