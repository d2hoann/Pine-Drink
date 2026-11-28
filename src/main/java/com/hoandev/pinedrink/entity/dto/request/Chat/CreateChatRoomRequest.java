package com.hoandev.pinedrink.entity.dto.request.Chat;
/**
 * Dữ liệu đầu vào để mở cuộc trò chuyện cho khách hàng.
 * @param branchId định danh chi nhánh
 * @param orderId định danh đơn hàng
 * @param title tiêu đề hiển thị
 */
public record CreateChatRoomRequest(
        String branchId,
        String orderId,
        String title
) {
}
