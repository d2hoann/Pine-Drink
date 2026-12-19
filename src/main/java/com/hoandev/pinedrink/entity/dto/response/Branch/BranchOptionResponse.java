package com.hoandev.pinedrink.entity.dto.response.Branch;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** Thông tin chi nhánh dùng làm lựa chọn trên giao diện. */
@Data
@Builder
public class BranchOptionResponse {
    private String id;
    private String code;
    private String name;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private boolean supportsPickup;
    private boolean supportsDelivery;
    private int averagePreparationMinutes;
    private List<BranchHoursResponse> hours;
}
