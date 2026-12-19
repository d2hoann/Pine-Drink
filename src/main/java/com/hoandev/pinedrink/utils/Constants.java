package com.hoandev.pinedrink.utils;

/** Tập hợp hằng số được dùng chung trong backend. */
public final class Constants {
    public static final String RECONCILIATION_VIEW = "RECONCILIATION_VIEW";
    public static final String RECONCILIATION_SUBMIT = "RECONCILIATION_SUBMIT";
    public static final String RECONCILIATION_APPROVE = "RECONCILIATION_APPROVE";

    /** Ngăn việc khởi tạo trực tiếp lớp tiện ích. */
    private Constants() {
    }

    /** Hằng số dùng cho Constants với tên {@code ROLE_ADMIN}. */
    public static final String ROLE_ADMIN = "ADMIN";
    /** Hằng số dùng cho Constants với tên {@code ROLE_CUSTOMER}. */
    public static final String ROLE_CUSTOMER = "CUSTOMER";
    /** Hằng số dùng cho Constants với tên {@code ROLE_MANAGER}. */
    public static final String ROLE_MANAGER = "MANAGER";
    /** Hằng số dùng cho Constants với tên {@code ROLE_DELIVERY}. */
    public static final String ROLE_DELIVERY = "DELIVERY";

    /** Hằng số dùng cho Constants với tên {@code STATUS_ACTIVE}. */
    public static final String STATUS_ACTIVE = "ACTIVE";
    /** Hằng số dùng cho Constants với tên {@code STATUS_INACTIVE}. */
    public static final String STATUS_INACTIVE = "INACTIVE";
    /** Hằng số dùng cho Constants với tên {@code STATUS_LOCKED}. */
    public static final String STATUS_LOCKED = "LOCKED";
    /** Hằng số dùng cho Constants với tên {@code STATUS_DELETED}. */
    public static final String STATUS_DELETED = "DELETED";

    /** Hằng số dùng cho Constants với tên {@code SCOPE_SYSTEM}. */
    public static final String SCOPE_SYSTEM = "SYSTEM";
    /** Hằng số dùng cho Constants với tên {@code SCOPE_BRANCH}. */
    public static final String SCOPE_BRANCH = "BRANCH";
    /** Hằng số dùng cho Constants với tên {@code TOKEN_TYPE_BEARER}. */
    public static final String TOKEN_TYPE_BEARER = "Bearer";

    /** Hằng số dùng cho Constants với tên {@code AUTH_PROVIDER_LOCAL}. */
    public static final String AUTH_PROVIDER_LOCAL = "LOCAL";
    /** Hằng số dùng cho Constants với tên {@code AUTH_PROVIDER_GOOGLE}. */
    public static final String AUTH_PROVIDER_GOOGLE = "GOOGLE";
}
