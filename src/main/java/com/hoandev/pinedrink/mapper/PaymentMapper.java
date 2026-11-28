package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.Order;
import com.hoandev.pinedrink.entity.PaymentTransaction;
import com.hoandev.pinedrink.entity.dto.response.Payment.PaymentTransactionResponse;
import org.springframework.stereotype.Component;

/** Ánh xạ thanh toán giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class PaymentMapper {

    /**
     * Ánh xạ dữ liệu giao dịch thanh toán sang cấu trúc phản hồi của API.
     *
     * @param transaction giao dịch
     * @param defaultOrderPaymentStatus trạng thái thanh toán mặc định của đơn
     * @return giao dịch thanh toán sau khi xử lý
     */
    public PaymentTransactionResponse toResponse(PaymentTransaction transaction, String defaultOrderPaymentStatus) {
        if (transaction == null) {
            return null;
        }

        Order order = transaction.getOrder();

        return PaymentTransactionResponse.builder()
                .id(transaction.getId())
                .transactionCode(transaction.getTransactionCode())
                .orderId(order != null ? order.getId() : null)
                .orderCode(order != null ? order.getOrderCode() : null)
                .provider(transaction.getProvider())
                .paymentMethod(transaction.getPaymentMethod())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .status(transaction.getStatus())
                .orderPaymentStatus(resolveOrderPaymentStatus(order, defaultOrderPaymentStatus))
                .paidAt(transaction.getPaidAt())
                .failedReason(transaction.getFailedReason())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }

    /**
     * Xác định trạng thái đơn hàng thanh toán từ dữ liệu hiện có.
     *
     * @param order đơn hàng
     * @param defaultOrderPaymentStatus trạng thái thanh toán mặc định của đơn
     * @return trạng thái thanh toán dùng để trả về cho đơn
     */
    private String resolveOrderPaymentStatus(Order order, String defaultOrderPaymentStatus) {
        if (order == null || order.getPaymentStatus() == null) {
            return defaultOrderPaymentStatus;
        }
        return order.getPaymentStatus();
    }
}
