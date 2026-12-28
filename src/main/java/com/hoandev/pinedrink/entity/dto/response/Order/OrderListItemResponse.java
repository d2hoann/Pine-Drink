package com.hoandev.pinedrink.entity.dto.response.Order;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Thông tin của một dòng đơn hàng trong danh sách. */
@Data
@Builder
public class OrderListItemResponse {
    private String id;
    private String orderCode;
    private String status;
    private String customerName;

    /** Số điện thoại người nhận. */
    private String customerPhone;

    /** Định danh chi nhánh. */
    private String branchId;

    /** Tên chi nhánh. */
    private String branchName;

    /** Phương thức thanh toán. */
    private String paymentMethod;
    private String orderType;
    private String paymentStatus;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private Integer totalItems;
    private String itemsPreview;
}
