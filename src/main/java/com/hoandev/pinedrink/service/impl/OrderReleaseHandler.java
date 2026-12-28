package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Order;
import com.hoandev.pinedrink.entity.OrderItem;
import com.hoandev.pinedrink.entity.PaymentTransaction;
import com.hoandev.pinedrink.entity.Refund;
import com.hoandev.pinedrink.entity.VoucherUsage;
import com.hoandev.pinedrink.entity.enums.PaymentStatus;
import com.hoandev.pinedrink.repository.OrderItemRepository;
import com.hoandev.pinedrink.repository.PaymentTransactionRepository;
import com.hoandev.pinedrink.repository.RefundRepository;
import com.hoandev.pinedrink.repository.VoucherRepository;
import com.hoandev.pinedrink.repository.VoucherUsageRepository;
import com.hoandev.pinedrink.service.BranchVariantDailyStockService;
import com.hoandev.pinedrink.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Trả lại những gì đơn đang giữ khi đơn bị hủy, từ chối hoặc hết hạn. */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderReleaseHandler {

    static final String USAGE_ACTIVE = Constants.STATUS_ACTIVE;
    private static final String USAGE_RELEASED = "RELEASED";
    private static final String REFUND_PENDING = "PENDING";
    private static final int MAX_REASON_LENGTH = 255;

    private final OrderItemRepository orderItemRepository;
    private final BranchVariantDailyStockService dailyStockService;
    private final VoucherRepository voucherRepository;
    private final VoucherUsageRepository voucherUsageRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final RefundRepository refundRepository;

    /**
     * Hoàn lượt voucher, hạn mức bán và ghi yêu cầu hoàn tiền nếu đơn đã thanh toán.
     *
     * @param order đơn hàng đã được khóa để cập nhật
     * @param reason lý do đóng đơn
     */
    @Transactional
    public void release(Order order, String reason) {
        // Cùng thứ tự khóa với lúc tạo đơn (voucher trước, hạn mức sau) để tránh deadlock.
        releaseVoucher(order);
        releaseStock(order);
        if (PaymentStatus.PAID.getValue().equals(order.getPaymentStatus())) {
            paymentTransactionRepository
                    .findFirstByOrderIdAndStatusOrderByPaidAtDesc(order.getId(), PaymentStatus.PAID.getValue())
                    .ifPresentOrElse(transaction -> requestRefund(transaction, reason),
                            () -> log.warn("Paid order closed without a paid transaction: orderId={}", order.getId()));
        }
    }

    /**
     * Ghi yêu cầu hoàn tiền chờ xử lý, mỗi giao dịch chỉ có một yêu cầu.
     *
     * @param transaction giao dịch đã thu tiền
     * @param reason lý do hoàn tiền
     */
    @Transactional
    public void requestRefund(PaymentTransaction transaction, String reason) {
        if (refundRepository.existsByTransactionId(transaction.getId())) {
            return;
        }
        Refund refund = new Refund();
        refund.setTransaction(transaction);
        refund.setRefundCode("RF-" + transaction.getId());
        refund.setAmount(transaction.getAmount());
        refund.setReason(limitReason(reason));
        refund.setStatus(REFUND_PENDING);
        refundRepository.save(refund);
        log.warn("Refund required: transactionId={}, amount={}, reason={}",
                transaction.getId(), transaction.getAmount(), reason);
    }

    /**
     * Ngày hạn mức mà đơn đã giữ. Đơn có thể được xử lý sau nửa đêm nên không dùng ngày hiện tại.
     *
     * @param order đơn hàng đã lưu
     * @return ngày đặt đơn
     */
    static LocalDate stockDate(Order order) {
        return order.getCreatedAt().toLocalDate();
    }

    private void releaseVoucher(Order order) {
        for (VoucherUsage usage : voucherUsageRepository.findByOrderIdAndStatus(order.getId(), USAGE_ACTIVE)) {
            usage.setStatus(USAGE_RELEASED);
            voucherUsageRepository.save(usage);
            voucherRepository.decreaseUsedCount(usage.getVoucher().getId());
        }
    }

    private void releaseStock(Order order) {
        for (OrderItem item : orderItemRepository.findByOrderIdWithVariant(order.getId())) {
            if (item.getVariant() != null) {
                dailyStockService.release(order.getBranch().getId(), item.getVariant().getId(),
                        stockDate(order), item.getQuantity(), order.getId());
            }
        }
    }

    private static String limitReason(String reason) {
        return reason == null || reason.length() <= MAX_REASON_LENGTH ? reason : reason.substring(0, MAX_REASON_LENGTH);
    }
}
