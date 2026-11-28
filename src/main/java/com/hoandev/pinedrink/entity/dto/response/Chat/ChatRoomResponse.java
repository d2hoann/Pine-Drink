package com.hoandev.pinedrink.entity.dto.response.Chat;

import java.time.LocalDateTime;

/**
 * Thông tin cuộc trò chuyện, người tham gia và tin nhắn gần nhất.
 *
 * @param id định danh cuộc trò chuyện
 * @param roomCode mã cuộc trò chuyện
 * @param roomType cuộc trò chuyện loại
 * @param customerAccountId định danh khách hàng tài khoản
 * @param customerName tên khách hàng
 * @param customerAvatarUrl URL ảnh đại diện của khách hàng
 * @param customerPhone khách hàng số điện thoại
 * @param branchId định danh chi nhánh
 * @param orderId định danh đơn hàng
 * @param title tiêu đề hiển thị
 * @param lastMessagePreview nội dung rút gọn của tin nhắn mới nhất
 * @param lastMessageAt thời điểm tin nhắn gần nhất
 * @param status mã trạng thái cần lọc hoặc áp dụng
 * @param createdAt thời điểm tạo
 */
public record ChatRoomResponse(
        String id,
        String roomCode,
        String roomType,
        String customerAccountId,
        String customerName,
        String customerAvatarUrl,
        String customerPhone,
        String branchId,
        String orderId,
        String title,
        String lastMessagePreview,
        LocalDateTime lastMessageAt,
        String status,
        LocalDateTime createdAt
) {
}
