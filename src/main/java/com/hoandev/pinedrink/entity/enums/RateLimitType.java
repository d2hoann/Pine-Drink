package com.hoandev.pinedrink.entity.enums;

/** Các loại giới hạn tần suất được sử dụng trong nghiệp vụ. */
public enum RateLimitType {
    /** Giá trị giới hạn tần suất loại mang mã {@code IP}. */
    IP,
    /** Người dùng. */
    USER,
    /** Giá trị giới hạn tần suất loại mang mã {@code GLOBAL}. */
    GLOBAL
}
