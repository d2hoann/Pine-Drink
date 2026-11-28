package com.hoandev.pinedrink.entity.enums;

/** Các loại phạm vi phân quyền được sử dụng trong nghiệp vụ. */
public enum ScopeType implements BaseEnum {
    /** Phạm vi toàn hệ thống. */
    SYSTEM("SYSTEM"),
    /** Giá trị phạm vi phân quyền loại mang mã {@code BRAND}. */
    BRAND("BRAND"),
    /** Phạm vi một chi nhánh. */
    BRANCH("BRANCH");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    ScopeType(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
