package com.hoandev.pinedrink.entity.dto.response.Branch;

import lombok.Builder;
import lombok.Data;

/** Dữ liệu rút gọn của chi nhánh dùng khi hiển thị danh sách. */
@Data
@Builder
public class BranchSummaryResponse {
    private String id;
    private String code;
    private String name;
    private String address;
    private String phone;
    private boolean supportsPickup;
    private boolean supportsDelivery;
    private int averagePreparationMinutes;
    private String status;
}
