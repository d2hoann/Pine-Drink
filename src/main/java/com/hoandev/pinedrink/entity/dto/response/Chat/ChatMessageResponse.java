package com.hoandev.pinedrink.entity.dto.response.Chat;

import java.time.LocalDateTime;
/**
 * Dữ liệu tin nhắn trả cho người tham gia cuộc trò chuyện.
 * @param id định danh tin nhắn
 * @param roomId định danh cuộc trò chuyện
 * @param senderAccountId định danh tài khoản gửi
 * @param senderType loại tài khoản gửi
 * @param senderName tên hiển thị của người gửi
 * @param messageType thông báo loại
 * @param content nội dung
 * @param metadata siêu dữ liệu gửi kèm
 * @param status mã trạng thái cần lọc hoặc áp dụng
 * @param createdAt thời điểm tạo
 */
public record ChatMessageResponse(
        String id,
        String roomId,
        String senderAccountId,
        String senderType,
        String senderName,
        String messageType,
        String content,
        String metadata,
        String status,
        LocalDateTime createdAt
) {
}
