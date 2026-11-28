package com.hoandev.pinedrink.realtime.payload;

import java.math.BigDecimal;
/**
 * Thông tin đơn gửi kèm sự kiện tạo đơn hàng.
 * @param orderId định danh đơn hàng
 * @param orderCode mã nghiệp vụ của đơn hàng
 * @param branchId định danh chi nhánh
 * @param customerAccountId định danh khách hàng tài khoản
 * @param totalAmount tổng số số tiền
 */
public record OrderCreatedPayload(
        String orderId,
        String orderCode,
        String branchId,
        String customerAccountId,
        BigDecimal totalAmount
) {
}
