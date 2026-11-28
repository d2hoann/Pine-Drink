package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.request.Payment.RecordOfflinePaymentRequest;
import com.hoandev.pinedrink.entity.dto.request.Payment.MomoCreatePaymentRequest;
import com.hoandev.pinedrink.entity.dto.request.Payment.MomoIpnRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.Payment.MomoCreatePaymentResponse;
import com.hoandev.pinedrink.entity.dto.response.Payment.MomoIpnResponse;
import com.hoandev.pinedrink.entity.dto.response.Payment.PaymentTransactionResponse;
import com.hoandev.pinedrink.service.PaymentService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Cung cấp API thanh toán. */
@RestController
@RequestMapping("/api/v1/payments")
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu thanh toán.
     *
     * @param paymentService dịch vụ thanh toán được sử dụng
     */
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Ghi nhận khoản thanh toán trực tiếp cho đơn hàng.
     *
     * @param request dữ liệu để ghi nhận thanh toán trực tiếp
     * @return phản hồi HTTP chứa kết quả giao dịch thanh toán
     */
    @PostMapping("/offline/record")
    @PreAuthorize("hasAuthority('PERM_ORDER_UPDATE_STATUS')")
    public ResponseEntity<BaseResponse<PaymentTransactionResponse>> recordOfflinePayment(
            @Valid @RequestBody RecordOfflinePaymentRequest request) {
        log.info("Recording offline payment: orderId={}, method={}", request.getOrderId(), request.getPaymentMethod());
        PaymentTransactionResponse response = paymentService.recordOfflinePayment(request);
        return ResponseEntity.ok(BaseResponse.success(response, "Offline payment recorded successfully"));
    }

    /**
     * Lấy trạng thái đơn hàng thanh toán.
     *
     * @param orderId định danh đơn hàng
     * @return phản hồi HTTP chứa kết quả giao dịch thanh toán
     */
    @GetMapping("/orders/{orderId}/status")
    @PreAuthorize("hasAnyAuthority('PERM_ORDER_VIEW', 'PERM_ORDER_VIEW_BRANCH', 'PERM_ORDER_VIEW_OWN')")
    public ResponseEntity<BaseResponse<PaymentTransactionResponse>> getOrderPaymentStatus(
            @PathVariable String orderId) {
        log.info("Getting payment status: orderId={}", orderId);
        PaymentTransactionResponse response = paymentService.getLatestOrderPaymentStatus(orderId);
        return ResponseEntity.ok(BaseResponse.success(response, "Payment status retrieved successfully"));
    }

    /**
     * Tạo Momo thanh toán.
     *
     * @param request dữ liệu của yêu cầu khởi tạo thanh toán MoMo
     * @return phản hồi HTTP chứa kết quả khởi tạo thanh toán MoMo
     */
    @PostMapping("/momo/create")
    @PreAuthorize("hasAnyAuthority('PERM_ORDER_VIEW', 'PERM_ORDER_VIEW_BRANCH', 'PERM_ORDER_VIEW_OWN')")
    public ResponseEntity<BaseResponse<MomoCreatePaymentResponse>> createMomoPayment(
            @Valid @RequestBody MomoCreatePaymentRequest request) {
        MomoCreatePaymentResponse response = paymentService.createMomoPayment(request);
        return ResponseEntity.ok(BaseResponse.success(response, "MoMo payment created successfully"));
    }

    /**
     * Tiếp nhận thông báo thanh toán MoMo để dịch vụ xử lý kết quả giao dịch.
     *
     * @param request dữ liệu của yêu cầu thông báo kết quả thanh toán từ MoMo
     * @return phản hồi HTTP chứa kết quả thông báo kết quả thanh toán từ MoMo
     */
    @PostMapping("/momo/ipn")
    public ResponseEntity<MomoIpnResponse> handleMomoIpn(@RequestBody MomoIpnRequest request) {
        log.info("Received MoMo IPN: orderId={}, requestId={}, resultCode={}, amount={}",
                request.getOrderId(), request.getRequestId(), request.getResultCode(), request.getAmount());
        return ResponseEntity.ok(paymentService.handleMomoIpn(request));
    }

    /**
     * Xác minh chữ ký dữ liệu MoMo gửi về trình duyệt. Việc ghi nhận giao dịch thuộc luồng IPN.
     *
     * @param params các trường do MoMo chuyển về qua trình duyệt
     * @return phản hồi HTTP chứa kết quả thông báo kết quả thanh toán từ MoMo
     */
    @GetMapping("/momo/return")
    public ResponseEntity<BaseResponse<MomoIpnResponse>> handleMomoReturn(@RequestParam Map<String, String> params) {
        MomoIpnResponse response = paymentService.handleMomoReturn(params);
        return ResponseEntity.ok(BaseResponse.success(response, "MoMo return verified"));
    }
}
