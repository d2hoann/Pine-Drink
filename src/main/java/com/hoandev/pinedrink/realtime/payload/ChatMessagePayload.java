package com.hoandev.pinedrink.realtime.payload;

import java.time.Instant;
/**
 * Nội dung gửi kèm sự kiện tin nhắn thời gian thực.
 * Payload là phần dữ liệu đi kèm trong event/message được bắn vào queue để consumer xử lý.
 * @param roomId định danh cuộc trò chuyện
 * @param messageId định danh thông báo
 * @param senderId định danh người gửi
 * @param senderType loại tài khoản gửi
 * @param senderName tên hiển thị của người gửi
 * @param messageType thông báo loại
 * @param content nội dung
 * @param metadata siêu dữ liệu gửi kèm
 * @param sentAt thời điểm gửi tin nhắn
 */
public record ChatMessagePayload(
        String roomId,
        String messageId,
        String senderId,
        String senderType,
        String senderName,
        String messageType,
        String content,
        String metadata,
        Instant sentAt
) {
}
