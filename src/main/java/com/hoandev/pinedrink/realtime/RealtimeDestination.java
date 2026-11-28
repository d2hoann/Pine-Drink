package com.hoandev.pinedrink.realtime;
/**
 * Utility class for defining realtime destinations.
 * là class gom toàn bộ đường dẫn WebSocket/STOMP destination về một chỗ.
 */
public final class RealtimeDestination {
    /** Ngăn việc khởi tạo trực tiếp lớp tiện ích. */
    private RealtimeDestination() {
    }

    /**
     * Tạo đích STOMP để nhận sự kiện đơn hàng.
     *
     * @param orderId định danh đơn hàng
     * @return tên đích STOMP
     */
    public static String orderTopic(String orderId) {
        return "/topic/orders." + orderId;
    }

    /**
     * Tạo đích STOMP để nhận sự kiện đơn hàng của chi nhánh.
     *
     * @param branchId định danh chi nhánh
     * @return tên đích STOMP
     */
    public static String branchOrdersTopic(String branchId) {
        return "/topic/branches." + branchId + ".orders";
    }

    /**
     * Tạo đích STOMP để nhận sự kiện cuộc trò chuyện.
     *
     * @param roomId định danh cuộc trò chuyện
     * @return tên đích STOMP
     */
    public static String chatRoomTopic(String roomId) {
        return "/topic/chat.rooms." + roomId;
    }

    /**
     * Tạo đích STOMP để nhận sự kiện danh sách cuộc trò chuyện theo chi nhánh.
     *
     * @param branchId định danh chi nhánh
     * @return tên đích STOMP
     */
    public static String branchChatRoomsTopic(String branchId) {
        return "/topic/branches." + branchId + ".chat.rooms";
    }
}
