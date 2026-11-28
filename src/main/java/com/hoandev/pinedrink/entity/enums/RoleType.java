package com.hoandev.pinedrink.entity.enums;

/** Các loại vai trò được sử dụng trong nghiệp vụ. */
public enum RoleType implements BaseEnum {
    /** Phạm vi toàn hệ thống. */
    SYSTEM("SYSTEM"),
    /** Giá trị vai trò loại mang mã {@code BRAND}. */
    BRAND("BRAND"),
    /** Phạm vi một chi nhánh. */
    BRANCH("BRANCH");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    RoleType(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
