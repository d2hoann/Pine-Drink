package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.configuration.OrderProperties;
import com.hoandev.pinedrink.entity.Order;
import com.hoandev.pinedrink.entity.OrderStatusHistory;
import com.hoandev.pinedrink.entity.enums.OrderStatus;
import com.hoandev.pinedrink.entity.enums.PaymentStatus;
import com.hoandev.pinedrink.realtime.RealtimeEventFactory;
import com.hoandev.pinedrink.realtime.RealtimeEventType;
import com.hoandev.pinedrink.realtime.RealtimePublishService;
import com.hoandev.pinedrink.realtime.payload.OrderStatusChangedPayload;
import com.hoandev.pinedrink.repository.OrderRepository;
import com.hoandev.pinedrink.repository.OrderStatusHistoryRepository;
import com.hoandev.pinedrink.service.OrderExpiryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/** Triển khai nghiệp vụ hết hạn đơn hàng theo hợp đồng của dịch vụ. */
@Service
@Slf4j
public class OrderExpiryServiceImpl implements OrderExpiryService {

    private static final String EXPIRED_REASON_TEMPLATE =
            "Order expired - not confirmed within %d minutes";

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final OrderReleaseHandler orderReleaseHandler;
    private final OrderProperties orderProperties;
    private final RealtimePublishService realtimePublishService;
    private final RealtimeEventFactory realtimeEventFactory;

    /**
     * Khởi tạo thành phần xử lý hết hạn đơn hàng với các phụ thuộc cần dùng.
     *
     * @param orderRepository repository truy cập đơn hàng
     * @param orderStatusHistoryRepository repository truy cập lịch sử trạng thái đơn hàng
     * @param orderReleaseHandler bộ hoàn hạn mức và lượt voucher
     * @param orderProperties cấu hình nghiệp vụ đơn hàng
     * @param realtimePublishService dịch vụ sự kiện thời gian thực Publish được sử dụng
     * @param realtimeEventFactory bộ đóng gói sự kiện thời gian thực
     */
    public OrderExpiryServiceImpl(OrderRepository orderRepository, OrderStatusHistoryRepository orderStatusHistoryRepository, OrderReleaseHandler orderReleaseHandler, OrderProperties orderProperties, RealtimePublishService realtimePublishService, RealtimeEventFactory realtimeEventFactory) {
        this.orderRepository = orderRepository;
        this.orderStatusHistoryRepository = orderStatusHistoryRepository;
        this.orderReleaseHandler = orderReleaseHandler;
        this.orderProperties = orderProperties;
        this.realtimePublishService = realtimePublishService;
        this.realtimeEventFactory = realtimeEventFactory;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public void expire(String orderId) {
        log.info("Processing order expiry: orderId={}", orderId);

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElse(null);

        if (order == null) {
            log.warn("Order not found for expiry: orderId={}", orderId);
            return;
        }

        if (!OrderStatus.PENDING.getValue().equals(order.getStatus())) {
            log.info("Order {} already processed: status={}", orderId, order.getStatus());
            return;
        }

        if (PaymentStatus.PAID.getValue().equals(order.getPaymentStatus())) {
            log.info("Order {} is paid and stays pending for staff confirmation", orderId);
            return;
        }

        Integer timeoutMinutes = orderProperties.getExpire().getTimeoutMinutes();
        String reason = EXPIRED_REASON_TEMPLATE.formatted(timeoutMinutes);

        order.setStatus(OrderStatus.REJECTED.getValue());
        order.setRejectedAt(java.time.LocalDateTime.now());
        order.setCancelReason(reason);

        orderReleaseHandler.release(order, reason);
        saveStatusHistory(order, OrderStatus.PENDING, OrderStatus.REJECTED, reason);

        log.info("Order auto-rejected: orderId={}, orderCode={}, createdAt={}",
                order.getId(), order.getOrderCode(), order.getCreatedAt());

        publishOrderExpiredEvent(order);
    }

    /**
     * Phát sự kiện đơn hàng Expired sự kiện.
     *
     * @param order đơn hàng
     */
    private void publishOrderExpiredEvent(Order order) {
        try {
            String customerAccountId = order.getCustomer() != null ? order.getCustomer().getId() : null;

            OrderStatusChangedPayload payload = new OrderStatusChangedPayload(
                    order.getId(),
                    order.getOrderCode(),
                    OrderStatus.PENDING.getValue(),
                    OrderStatus.REJECTED.getValue(),
                    order.getCancelReason(),
                    order.getBranch().getId(),
                    customerAccountId);

            var event = realtimeEventFactory.create(
                    RealtimeEventType.ORDER_STATUS_CHANGED,
                    customerAccountId,
                    "ORDER",
                    order.getId(),
                    payload);

            realtimePublishService.publishOrderEvent(order.getId(), event);
            realtimePublishService.publishBranchOrderEvent(order.getBranch().getId(), event);
            log.debug("Published ORDER_STATUS_CHANGED event for expired order: orderId={}", order.getId());
        } catch (Exception e) {
            log.error("Failed to publish ORDER_STATUS_CHANGED event for expired order: orderId={}", order.getId(), e);
        }
    }

    /**
     * Lưu lịch sử chuyển trạng thái của đơn.
     *
     * @param order đơn hàng
     * @param oldStatus trạng thái trước khi cập nhật
     * @param newStatus trạng thái sau khi cập nhật
     * @param reason lý do
     */
    private void saveStatusHistory(Order order, OrderStatus oldStatus,
                                   OrderStatus newStatus, String reason) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setOldStatus(oldStatus.getValue());
        history.setNewStatus(newStatus.getValue());
        history.setReason(reason);
        orderStatusHistoryRepository.save(history);
    }
}
