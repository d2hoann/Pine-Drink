package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.Account;
import com.hoandev.pinedrink.entity.ChatMessage;
import com.hoandev.pinedrink.entity.ChatRoom;
import com.hoandev.pinedrink.entity.dto.response.Chat.ChatMessageResponse;
import com.hoandev.pinedrink.entity.dto.response.Chat.ChatRoomResponse;
import org.springframework.stereotype.Component;

/** Ánh xạ trò chuyện giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class ChatMapper {

    /**
     * Ánh xạ dữ liệu cuộc trò chuyện sang cấu trúc phản hồi của API.
     *
     * @param room cuộc trò chuyện
     * @return cuộc trò chuyện sau khi xử lý
     */
    public ChatRoomResponse toRoomResponse(ChatRoom room) {
        if (room == null) {
            return null;
        }
        Account customer = room.getCustomerAccount();
        return new ChatRoomResponse(
                room.getId(),
                room.getRoomCode(),
                room.getRoomType(),
                customer != null ? customer.getId() : null,
                customer != null ? customer.getFullName() : null,
                customer != null ? customer.getAvatarUrl() : null,
                customer != null ? customer.getPhone() : null,
                room.getBranch() != null ? room.getBranch().getId() : null,
                room.getOrder() != null ? room.getOrder().getId() : null,
                room.getTitle(),
                room.getLastMessagePreview(),
                room.getLastMessageAt(),
                room.getStatus(),
                room.getCreatedAt()
        );
    }

    /**
     * Ánh xạ dữ liệu tin nhắn sang cấu trúc phản hồi của API.
     *
     * @param message thông báo
     * @return tin nhắn sau khi xử lý
     */
    public ChatMessageResponse toMessageResponse(ChatMessage message) {
        if (message == null) {
            return null;
        }
        Account sender = message.getSenderAccount();
        return new ChatMessageResponse(
                message.getId(),
                message.getRoom().getId(),
                sender != null ? sender.getId() : null,
                message.getSenderType(),
                sender != null ? sender.getFullName() : null,
                message.getMessageType(),
                message.getContent(),
                message.getMetadata(),
                message.getStatus(),
                message.getCreatedAt()
        );
    }
}
