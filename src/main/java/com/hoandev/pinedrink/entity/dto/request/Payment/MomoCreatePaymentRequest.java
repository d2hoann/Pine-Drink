package com.hoandev.pinedrink.entity.dto.request.Payment;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/** Dữ liệu đầu vào để tạo yêu cầu thanh toán MoMo cho đơn hàng. */
@Getter
@Setter
public class MomoCreatePaymentRequest {
    @NotBlank(message = "Order id is required")
    private String orderId;

    private String orderInfo;
    private String extraData;
}
