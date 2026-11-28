package com.hoandev.pinedrink.realtime.payload;

/**
 * Thông tin chuyển trạng thái gửi kèm sự kiện đơn hàng.
 * @param orderId định danh đơn hàng
 * @param orderCode mã nghiệp vụ của đơn hàng
 * @param oldStatus trạng thái trước khi cập nhật
 * @param newStatus trạng thái sau khi cập nhật
 * @param reason lý do
 * @param branchId định danh chi nhánh
 * @param customerAccountId định danh khách hàng tài khoản
 */
public record OrderStatusChangedPayload(
        String orderId,
        String orderCode,
        String oldStatus,
        String newStatus,
        String reason,
        String branchId,
        String customerAccountId
) {
}
