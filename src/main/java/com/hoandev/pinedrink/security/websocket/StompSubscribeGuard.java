package com.hoandev.pinedrink.security.websocket;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.security.Principal;

/** Kiểm tra quyền truy cập đích STOMP theo tài khoản và phạm vi. */
@Component
public class StompSubscribeGuard {

    /**
     * Kiểm tra danh tính và phạm vi quyền trước khi cho đăng ký đích STOMP.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param destination đích gửi hoặc đăng ký STOMP
     */
    public void assertCanSubscribe(Principal principal, String destination) {
        if (destination == null) {
            return;
        }

        if (destination.startsWith("/user/queue/")) {
            requireAuthenticated(principal);
        }
        if (destination.startsWith("/topic/orders.")
                || destination.startsWith("/topic/branches.")
                || destination.startsWith("/topic/chat.rooms.")) {
            requireAuthenticated(principal);
        }
    }

    /**
     * Yêu cầu phiên STOMP có danh tính đã xác thực.
     *
     * @param principal danh tính đã xác thực của người thao tác
     */
    private void requireAuthenticated(Principal principal) {
        if (principal == null) {
            throw new AccessDeniedException("Authentication is required for this realtime destination");
        }
    }
}
