package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.Voucher;
import com.hoandev.pinedrink.entity.dto.request.Voucher.CreateVoucherRequest;
import com.hoandev.pinedrink.entity.dto.request.Voucher.UpdateVoucherRequest;
import com.hoandev.pinedrink.entity.dto.response.Voucher.VoucherResponse;
import com.hoandev.pinedrink.entity.dto.response.Voucher.VoucherSummaryResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Ánh xạ mã ưu đãi giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class VoucherMapper {

    /**
     * Ánh xạ dữ liệu đầu vào để tạo bản ghi mã ưu đãi.
     *
     * @param request dữ liệu để tạo mã ưu đãi
     * @param normalizedCode mã đã được chuẩn hóa
     * @return mã ưu đãi sau khi xử lý
     */
    public Voucher toEntity(CreateVoucherRequest request, String normalizedCode) {
        if (request == null) {
            return null;
        }

        Voucher voucher = new Voucher();
        voucher.setCode(normalizedCode);
        voucher.setName(trimToNull(request.getName()));
        voucher.setDescription(trimToNull(request.getDescription()));
        voucher.setDiscountType(request.getDiscountType().getValue());
        voucher.setDiscountValue(request.getDiscountValue());
        voucher.setMaxDiscountAmount(resolveMaxDiscountAmount(request.getDiscountType().getValue(), request.getMaxDiscountAmount()));
        voucher.setMinOrderAmount(defaultMinOrderAmount(request.getMinOrderAmount()));
        voucher.setUsageLimit(request.getUsageLimit());
        voucher.setUsageLimitPerCustomer(request.getUsageLimitPerCustomer());
        voucher.setStartAt(request.getStartAt());
        voucher.setEndAt(request.getEndAt());
        return voucher;
    }

    /**
     * Áp dụng dữ liệu thay đổi lên đối tượng mã ưu đãi hiện có.
     *
     * @param voucher mã ưu đãi
     * @param request dữ liệu để cập nhật mã ưu đãi
     * @param normalizedCode mã đã được chuẩn hóa
     */
    public void updateEntity(Voucher voucher, UpdateVoucherRequest request, String normalizedCode) {
        if (voucher == null || request == null) {
            return;
        }

        voucher.setCode(normalizedCode);
        voucher.setName(trimToNull(request.getName()));
        voucher.setDescription(trimToNull(request.getDescription()));
        voucher.setDiscountType(request.getDiscountType().getValue());
        voucher.setDiscountValue(request.getDiscountValue());
        voucher.setMaxDiscountAmount(resolveMaxDiscountAmount(request.getDiscountType().getValue(), request.getMaxDiscountAmount()));
        voucher.setMinOrderAmount(defaultMinOrderAmount(request.getMinOrderAmount()));
        voucher.setUsageLimit(request.getUsageLimit());
        voucher.setUsageLimitPerCustomer(request.getUsageLimitPerCustomer());
        voucher.setStartAt(request.getStartAt());
        voucher.setEndAt(request.getEndAt());
        if (request.getStatus() != null) {
            voucher.setStatus(request.getStatus().getValue());
        }
    }

    /**
     * Ánh xạ dữ liệu mã ưu đãi sang cấu trúc phản hồi của API.
     *
     * @param voucher mã ưu đãi
     * @param branchIds danh sách định danh chi nhánh
     * @return mã ưu đãi sau khi xử lý
     */
    public VoucherResponse toResponse(Voucher voucher, List<String> branchIds) {
        if (voucher == null) {
            return null;
        }

        return VoucherResponse.builder()
                .id(voucher.getId())
                .code(voucher.getCode())
                .name(voucher.getName())
                .description(voucher.getDescription())
                .discountType(voucher.getDiscountType())
                .discountValue(voucher.getDiscountValue())
                .maxDiscountAmount(voucher.getMaxDiscountAmount())
                .minOrderAmount(voucher.getMinOrderAmount())
                .usageLimit(voucher.getUsageLimit())
                .usedCount(voucher.getUsedCount())
                .usageLimitPerCustomer(voucher.getUsageLimitPerCustomer())
                .startAt(voucher.getStartAt())
                .endAt(voucher.getEndAt())
                .status(voucher.getStatus())
                .branchIds(branchIds)
                .createdAt(voucher.getCreatedAt())
                .updatedAt(voucher.getUpdatedAt())
                .build();
    }

    /**
     * Ánh xạ thông tin tóm tắt mã ưu đãi để hiển thị trong danh sách.
     *
     * @param voucher mã ưu đãi
     * @return dữ liệu mã ưu đãi được trả cho bên gọi
     */
    public VoucherSummaryResponse toSummaryResponse(Voucher voucher) {
        if (voucher == null) {
            return null;
        }

        return VoucherSummaryResponse.builder()
                .id(voucher.getId())
                .code(voucher.getCode())
                .name(voucher.getName())
                .discountType(voucher.getDiscountType())
                .discountValue(voucher.getDiscountValue())
                .maxDiscountAmount(voucher.getMaxDiscountAmount())
                .minOrderAmount(voucher.getMinOrderAmount())
                .usageLimit(voucher.getUsageLimit())
                .usedCount(voucher.getUsedCount())
                .startAt(voucher.getStartAt())
                .endAt(voucher.getEndAt())
                .status(voucher.getStatus())
                .build();
    }

    /**
     * Lấy giá trị mặc định của Min đơn hàng số tiền.
     *
     * @param minOrderAmount giá trị đơn tối thiểu được áp dụng ưu đãi
     * @return giá trị mặc định của Min đơn hàng số tiền
     */
    private BigDecimal defaultMinOrderAmount(BigDecimal minOrderAmount) {
        return minOrderAmount != null ? minOrderAmount : BigDecimal.ZERO;
    }

    /**
     * Xác định Max Discount số tiền từ dữ liệu hiện có.
     *
     * @param discountType kiểu tính giảm giá
     * @param maxDiscountAmount mức giảm tối đa
     * @return mức giới hạn giảm giá theo loại ưu đãi
     */
    private BigDecimal resolveMaxDiscountAmount(String discountType, BigDecimal maxDiscountAmount) {
        return "PERCENTAGE".equals(discountType) ? maxDiscountAmount : null;
    }

    /**
     * Bỏ khoảng trắng đầu cuối và đổi chuỗi rỗng thành null.
     *
     * @param value giá trị
     * @return chuỗi đã bỏ khoảng trắng hoặc {@code null} nếu không có nội dung
     */
    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
