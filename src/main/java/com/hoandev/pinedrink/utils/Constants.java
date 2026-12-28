package com.hoandev.pinedrink.utils;

import java.time.format.DateTimeFormatter;

/** Tập hợp hằng số được dùng chung trong backend. */
public final class Constants {

    // Vai trò
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_DELIVERY = "DELIVERY";

    // Mã quyền kiểm tra theo chi nhánh
    public static final String ATTENDANCE_VIEW = "ATTENDANCE_VIEW";
    public static final String ATTENDANCE_MANAGE = "ATTENDANCE_MANAGE";
    public static final String PAYROLL_VIEW = "PAYROLL_VIEW";
    public static final String PAYROLL_MANAGE = "PAYROLL_MANAGE";
    public static final String RECONCILIATION_VIEW = "RECONCILIATION_VIEW";
    public static final String RECONCILIATION_SUBMIT = "RECONCILIATION_SUBMIT";
    public static final String RECONCILIATION_APPROVE = "RECONCILIATION_APPROVE";

    // Trạng thái bản ghi
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_LOCKED = "LOCKED";
    public static final String STATUS_DELETED = "DELETED";

    // Phạm vi phân quyền
    public static final String SCOPE_SYSTEM = "SYSTEM";
    public static final String SCOPE_BRANCH = "BRANCH";

    // Đăng nhập
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    /** Phần đứng trước token trong header Authorization. */
    public static final String BEARER_PREFIX = TOKEN_TYPE_BEARER + " ";
    public static final String AUTH_PROVIDER_LOCAL = "LOCAL";
    public static final String AUTH_PROVIDER_GOOGLE = "GOOGLE";

    // Quy tắc nhập liệu
    public static final String USERNAME_PATTERN = "^[a-zA-Z0-9_]+$";
    public static final String USERNAME_MESSAGE = "Username can only contain letters, numbers and underscores";
    public static final String PHONE_PATTERN = "^[0-9]{10,20}$";
    public static final String PHONE_MESSAGE = "Phone must be between 10 and 20 digits";
    public static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
    public static final String PASSWORD_MESSAGE =
            "Password must contain at least one uppercase letter, one lowercase letter, one number and one special character";
    public static final String NEW_PASSWORD_MESSAGE =
            "New password must contain at least one uppercase letter, one lowercase letter, one number and one special character";

    // Đơn hàng
    /** Thu tiền khi giao hàng, không phải cổng thanh toán nên không nằm trong PaymentProvider. */
    public static final String PAYMENT_METHOD_COD = "COD";

    // Ngày giờ
    public static final String DEFAULT_TIMEZONE = "Asia/Ho_Chi_Minh";
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Báo cáo và tệp
    public static final long MAX_REPORT_RANGE_DAYS = 366;
    public static final String XLSX_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    /** Ngăn việc khởi tạo trực tiếp lớp tiện ích. */
    private Constants() {
    }
}
