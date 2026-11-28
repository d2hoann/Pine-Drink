package com.hoandev.pinedrink.realtime;
/**
 * Interface for publishing realtime events.
 * là interface cho phép các service khác bắn event realtime vào hệ thống.
 */
public interface RealtimePublishService {
    /**
     * Tạo đích STOMP để nhận sự kiện Publish To.
     *
     * @param <T> kiểu của dữ liệu được xử lý
     * @param destination đích gửi hoặc đăng ký STOMP
     * @param event sự kiện
     */
    <T> void publishToTopic(String destination, RealtimeEvent<T> event);
    /**
     * Gửi sự kiện đến người dùng được chỉ định.
     *
     * @param <T> kiểu của dữ liệu được xử lý
     * @param accountId định danh tài khoản
     * @param destination đích gửi hoặc đăng ký STOMP
     * @param event sự kiện
     */
    <T> void publishToUser(String accountId, String destination, RealtimeEvent<T> event);
    /**
     * Gửi sự kiện đơn hàng đến đích thời gian thực tương ứng.
     *
     * @param <T> kiểu của dữ liệu được xử lý
     * @param orderId định danh đơn hàng
     * @param event sự kiện
     */
    <T> void publishOrderEvent(String orderId, RealtimeEvent<T> event);
    /**
     * Gửi sự kiện chi nhánh đơn hàng đến đích thời gian thực tương ứng.
     *
     * @param <T> kiểu của dữ liệu được xử lý
     * @param branchId định danh chi nhánh
     * @param event sự kiện
     */
    <T> void publishBranchOrderEvent(String branchId, RealtimeEvent<T> event);
    /**
     * Gửi sự kiện cuộc trò chuyện đến đích thời gian thực tương ứng.
     *
     * @param <T> kiểu của dữ liệu được xử lý
     * @param roomId định danh cuộc trò chuyện
     * @param event sự kiện
     */
    <T> void publishChatRoomEvent(String roomId, RealtimeEvent<T> event);
    /**
     * Gửi sự kiện chi nhánh cuộc trò chuyện đến đích thời gian thực tương ứng.
     *
     * @param <T> kiểu của dữ liệu được xử lý
     * @param branchId định danh chi nhánh
     * @param event sự kiện
     */
    <T> void publishBranchChatRoomEvent(String branchId, RealtimeEvent<T> event);
}
