package com.hoandev.pinedrink.entity.dto.request.Chat;

import jakarta.validation.constraints.NotBlank;
/**
 * Dữ liệu cần để gửi tin nhắn vào cuộc trò chuyện.
 * @param roomId định danh cuộc trò chuyện
 * @param messageType thông báo loại
 * @param content nội dung
 * @param metadata siêu dữ liệu gửi kèm
 */
public record SendChatMessageRequest(
        @NotBlank String roomId,
        String messageType,
        String content,
        String metadata
) {
}
