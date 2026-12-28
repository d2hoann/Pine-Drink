package com.hoandev.pinedrink.security.websocket;

import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.repository.ChatRoomRepository;
import com.hoandev.pinedrink.repository.OrderRepository;
import com.hoandev.pinedrink.security.scope.AccessScopeContext;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.ChatAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Kiểm tra quyền truy cập đích STOMP theo tài khoản và phạm vi. */
@Component
@RequiredArgsConstructor
public class StompSubscribeGuard {

    // Chỉ nhận định danh cụ thể, không nhận ký tự đại diện "*" và "#" của RabbitMQ.
    private static final String ID = "([A-Za-z0-9-]+)";
    private static final Pattern USER_QUEUE = Pattern.compile("/user/queue/[A-Za-z0-9-]+");
    private static final Pattern ORDER_TOPIC = Pattern.compile("/topic/orders\\." + ID);
    private static final Pattern BRANCH_TOPIC = Pattern.compile("/topic/branches\\." + ID + "\\.(?:orders|chat\\.rooms)");
    private static final Pattern CHAT_ROOM_TOPIC = Pattern.compile("/topic/chat\\.rooms\\." + ID);

    private final OrderRepository orderRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final AccessScopeService accessScopeService;
    private final ChatAccessService chatAccessService;

    /**
     * Kiểm tra tài khoản có được nghe đích STOMP hay không. Đích lạ luôn bị từ chối.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param destination đích đăng ký STOMP
     * @return {@code true} nếu được phép đăng ký
     */
    public boolean canSubscribe(Principal principal, String destination) {
        if (principal == null || destination == null) {
            return false;
        }
        if (USER_QUEUE.matcher(destination).matches()) {
            return true;
        }
        String accountId = principal.getName();
        Matcher order = ORDER_TOPIC.matcher(destination);
        if (order.matches()) {
            return orderRepository.findById(order.group(1))
                    .filter(found -> isAllowed(() -> accessScopeService.assertCanViewOrder(found, accountId)))
                    .isPresent();
        }
        Matcher branch = BRANCH_TOPIC.matcher(destination);
        if (branch.matches()) {
            AccessScopeContext scope = accessScopeService.resolveScopeByAccountId(accountId);
            return scope.fullAccess() || scope.branchIds().contains(branch.group(1));
        }
        Matcher room = CHAT_ROOM_TOPIC.matcher(destination);
        if (room.matches()) {
            return chatRoomRepository.findById(room.group(1))
                    .filter(found -> isAllowed(() -> chatAccessService.assertCanAccessRoom(found, accountId)))
                    .isPresent();
        }
        return false;
    }

    private static boolean isAllowed(Runnable assertion) {
        try {
            assertion.run();
            return true;
        } catch (BaseException e) {
            return false;
        }
    }
}
