package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.request.Chat.SendChatMessageRequest;
import com.hoandev.pinedrink.entity.dto.response.Chat.ChatMessageResponse;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.security.websocket.StompPrincipal;
import com.hoandev.pinedrink.service.ChatMessageService;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;
/**
 * Controller for handling real-time chat messages.
 */
@Controller
public class ChatRealtimeController {

    private final ChatMessageService chatMessageService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu trò chuyện sự kiện thời gian thực.
     *
     * @param chatMessageService dịch vụ tin nhắn được sử dụng
     */
    public ChatRealtimeController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    /**
     * Tiếp nhận tin nhắn gửi qua STOMP và chuyển cho dịch vụ trò chuyện.
     *
     * @param request dữ liệu để gửi tin nhắn
     * @param principal danh tính đã xác thực của người thao tác
     * @return tin nhắn sau khi xử lý
     */
    @MessageMapping("/chat.send")
    public ChatMessageResponse send(@Valid @Payload SendChatMessageRequest request, Principal principal) {
        if (!(principal instanceof StompPrincipal stompPrincipal)) {
            throw new BaseException(ErrorCode.CHAT_004);
        }
        return chatMessageService.send(request, stompPrincipal.getName());
    }
}
