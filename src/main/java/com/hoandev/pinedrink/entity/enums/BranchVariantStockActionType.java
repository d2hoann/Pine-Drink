package com.hoandev.pinedrink.entity.enums;

import lombok.Getter;

/** Các loại chi nhánh biến thể Stock Action được sử dụng trong nghiệp vụ. */
@Getter
public enum BranchVariantStockActionType {
    /** Giá trị chi nhánh biến thể Stock Action loại mang mã {@code SET_QUOTA}. */
    SET_QUOTA("SET_QUOTA"),
    /** Giá trị chi nhánh biến thể Stock Action loại mang mã {@code COPY_QUOTA}. */
    COPY_QUOTA("COPY_QUOTA"),
    /** Giá trị chi nhánh biến thể Stock Action loại mang mã {@code ADJUST}. */
    ADJUST("ADJUST"),
    /** Giá trị chi nhánh biến thể Stock Action loại mang mã {@code RESERVE}. */
    RESERVE("RESERVE"),
    /** Giá trị chi nhánh biến thể Stock Action loại mang mã {@code SOLD}. */
    SOLD("SOLD"),
    /** Giá trị chi nhánh biến thể Stock Action loại mang mã {@code RELEASE}. */
    RELEASE("RELEASE");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    BranchVariantStockActionType(String value) {
        this.value = value;
    }
}
