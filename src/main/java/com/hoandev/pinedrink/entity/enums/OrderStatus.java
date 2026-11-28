package com.hoandev.pinedrink.entity.enums;

/** Các trạng thái của đơn hàng. */
public enum OrderStatus implements BaseEnum {
    /** Đang chờ xử lý. */
    PENDING("PENDING"),
    /** Đã xác nhận. */
    CONFIRMED("CONFIRMED"),
    /** Đang chuẩn bị đơn. */
    PREPARING("PREPARING"),
    /** Đơn sẵn sàng để nhận. */
    READY("READY"),
    /** Đơn đang trên đường giao. */
    DELIVERING("DELIVERING"),
    /** Đã hoàn tất. */
    COMPLETED("COMPLETED"),
    /** Đã hủy. */
    CANCELLED("CANCELLED"),
    /** Bị từ chối. */
    REJECTED("REJECTED");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    OrderStatus(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
