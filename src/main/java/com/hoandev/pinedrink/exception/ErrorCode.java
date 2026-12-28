package com.hoandev.pinedrink.exception;

/** Danh mục mã lỗi nghiệp vụ và thông điệp mặc định tương ứng. */
public enum ErrorCode {
    /** Dữ liệu gửi lên chưa hợp lệ. */
    COM_001("COM_001", "Dữ liệu gửi lên chưa hợp lệ"),
    /** Hệ thống đang gặp sự cố. Vui lòng thử lại sau. */
    COM_002("COM_002", "Hệ thống đang gặp sự cố. Vui lòng thử lại sau"),
    /** Dữ liệu gửi lên không đúng định dạng. */
    COM_003("COM_003", "Dữ liệu gửi lên không đúng định dạng"),
    /** Tham số yêu cầu chưa hợp lệ. */
    COM_004("COM_004", "Tham số yêu cầu chưa hợp lệ"),
    /** Không tìm thấy dữ liệu phù hợp. */
    COM_005("COM_005", "Không tìm thấy dữ liệu phù hợp"),
    /** Dữ liệu đang được sử dụng nên không thể xóa. */
    COM_006("COM_006", "Dữ liệu đang được sử dụng nên không thể xóa"),

    /** Tên đăng nhập/email hoặc mật khẩu chưa đúng. */
    AUTH_001("AUTH_001", "Tên đăng nhập/email hoặc mật khẩu chưa đúng"),
    /** Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại. */
    AUTH_002("AUTH_002", "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại"),
    /** Thông tin xác thực không hợp lệ. Vui lòng đăng nhập lại. */
    AUTH_003("AUTH_003", "Thông tin xác thực không hợp lệ. Vui lòng đăng nhập lại"),
    /** Phiên đăng nhập không còn hiệu lực. Vui lòng đăng nhập lại. */
    AUTH_004("AUTH_004", "Phiên đăng nhập không còn hiệu lực. Vui lòng đăng nhập lại"),
    /** Tài khoản đang bị khóa. Vui lòng liên hệ quản trị viên. */
    AUTH_005("AUTH_005", "Tài khoản đang bị khóa. Vui lòng liên hệ quản trị viên"),
    /** Tài khoản chưa được kích hoạt. Vui lòng xác thực OTP trước khi đăng nhập. */
    AUTH_006("AUTH_006", "Tài khoản chưa được kích hoạt. Vui lòng xác thực OTP trước khi đăng nhập"),
    /** Bạn chưa có quyền thực hiện thao tác này. */
    AUTH_007("AUTH_007", "Bạn chưa có quyền thực hiện thao tác này"),
    /** Bạn thao tác quá nhiều lần. Vui lòng thử lại sau ít phút. */
    AUTH_008("AUTH_008", "Bạn thao tác quá nhiều lần. Vui lòng thử lại sau ít phút"),
    /** Dịch vụ giới hạn truy cập đang tạm thời gián đoạn. */
    AUTH_009("AUTH_009", "Dịch vụ giới hạn truy cập đang tạm thời gián đoạn"),
    /** Mật khẩu chưa đủ mạnh. */
    AUTH_010("AUTH_010", "Mật khẩu chưa đủ mạnh"),
    /** Mã đặt lại mật khẩu đã hết hạn. */
    AUTH_011("AUTH_011", "Mã đặt lại mật khẩu đã hết hạn"),
    /** Không tìm thấy tài khoản tương ứng. */
    AUTH_012("AUTH_012", "Không tìm thấy tài khoản tương ứng"),
    /** Tên đăng nhập này đã được sử dụng. */
    AUTH_013("AUTH_013", "Tên đăng nhập này đã được sử dụng"),
    /** Email này đã được sử dụng. */
    AUTH_014("AUTH_014", "Email này đã được sử dụng"),
    /** Số điện thoại này đã được sử dụng. */
    AUTH_015("AUTH_015", "Số điện thoại này đã được sử dụng"),
    /** Mã OTP chưa đúng. Vui lòng kiểm tra lại. */
    AUTH_016("AUTH_016", "Mã OTP chưa đúng. Vui lòng kiểm tra lại"),
    /** Mã OTP đã hết hạn. Vui lòng gửi lại mã mới. */
    AUTH_017("AUTH_017", "Mã OTP đã hết hạn. Vui lòng gửi lại mã mới"),
    /** Tài khoản này đã được kích hoạt. */
    AUTH_018("AUTH_018", "Tài khoản này đã được kích hoạt"),
    /** Bạn đã nhập sai OTP quá số lần cho phép. Vui lòng gửi lại mã mới. */
    AUTH_019("AUTH_019", "Bạn đã nhập sai OTP quá số lần cho phép. Vui lòng gửi lại mã mới"),
    /** Vui lòng chờ 60 giây trước khi yêu cầu gửi lại OTP. */
    AUTH_020("AUTH_020", "Vui lòng chờ 60 giây trước khi yêu cầu gửi lại OTP"),
    /** Tài khoản chưa được gán vào trung tâm hoạt động. */
    AUTH_021("AUTH_021", "Tài khoản chưa được gán vào trung tâm hoạt động"),
    /** Kênh đăng ký không hợp lệ. */
    AUTH_022("AUTH_022", "Kênh đăng ký không hợp lệ"),
    /** Kênh đăng ký này hiện chưa mở đăng ký công khai. */
    AUTH_023("AUTH_023", "Kênh đăng ký này hiện chưa mở đăng ký công khai"),
    /** Tên miền trung tâm đã tồn tại. */
    AUTH_024("AUTH_024", "Tên miền trung tâm đã tồn tại"),
    /** Tài khoản đã có mật khẩu đăng nhập. */
    AUTH_025("AUTH_025", "Tài khoản đã có mật khẩu đăng nhập"),
    /** Tài khoản chưa thiết lập mật khẩu đăng nhập. */
    AUTH_026("AUTH_026", "Tài khoản chưa thiết lập mật khẩu đăng nhập"),
    /** Mật khẩu xác nhận không khớp. */
    AUTH_027("AUTH_027", "Mật khẩu xác nhận không khớp"),
    /** Yêu cầu này cần phải đăng nhập. */
    AUTH_028("AUTH_027", "Yêu cầu này cần phải đăng nhập"),
    /** Thiếu mã xác thực Google. */
    AUTH_GOOGLE_001("AUTH_GOOGLE_001", "Thiếu mã xác thực Google"),
    /** Mã xác thực Google không hợp lệ. */
    AUTH_GOOGLE_002("AUTH_GOOGLE_002", "Mã xác thực Google không hợp lệ"),
    /** Email Google chưa được xác minh. */
    AUTH_GOOGLE_003("AUTH_GOOGLE_003", "Email Google chưa được xác minh"),
    /** Email này đã được dùng bởi phương thức đăng nhập khác. */
    AUTH_GOOGLE_004("AUTH_GOOGLE_004", "Email này đã được dùng bởi phương thức đăng nhập khác"),
    /** Tài khoản Google không khớp với tài khoản hiện có. */
    AUTH_GOOGLE_005("AUTH_GOOGLE_005", "Tài khoản Google không khớp với tài khoản hiện có"),

    /** Bạn thao tác quá nhiều lần. Vui lòng thử lại sau ít phút. */
    RATE_LIMIT_EXCEEDED("RATE_001", "Bạn thao tác quá nhiều lần. Vui lòng thử lại sau ít phút"),

    /** Không tìm thấy vai trò phù hợp. */
    ROLE_NOT_FOUND("ROLE_001", "Không tìm thấy vai trò phù hợp"),
    /** Không tìm thấy phạm vi quyền phù hợp. */
    SCOPE_NOT_FOUND("SCOPE_001", "Không tìm thấy phạm vi quyền phù hợp"),

    /** Không tìm thấy hồ sơ khách hàng. */
    CUSTOMER_001("CUSTOMER_001", "Không tìm thấy hồ sơ khách hàng"),
    /** Không tìm thấy địa chỉ khách hàng. */
    CUSTOMER_002("CUSTOMER_002", "Không tìm thấy địa chỉ khách hàng"),
    /** Địa chỉ này không thuộc khách hàng hiện tại. */
    CUSTOMER_003("CUSTOMER_003", "Địa chỉ này không thuộc khách hàng hiện tại"),
    /** Không thể xóa địa chỉ mặc định. */
    CUSTOMER_004("CUSTOMER_004", "Không thể xóa địa chỉ mặc định"),
    /** Khách hàng đã có địa chỉ mặc định. */
    CUSTOMER_005("CUSTOMER_005", "Khách hàng đã có địa chỉ mặc định"),

    /** Không tìm thấy chi nhánh. */
    BRANCH_001("BRANCH_001", "Không tìm thấy chi nhánh"),
    /** Mã chi nhánh đã tồn tại. */
    BRANCH_002("BRANCH_002", "Mã chi nhánh đã tồn tại"),
    /** Không tìm thấy phạm vi chi nhánh. */
    BRANCH_003("BRANCH_003", "Không tìm thấy phạm vi chi nhánh"),
    /** Chi nhánh đã ngừng hoạt động. */
    BRANCH_004("BRANCH_004", "Chi nhánh đã ngừng hoạt động"),
    /** Không tìm thấy giờ hoạt động của chi nhánh. */
    BRANCH_005("BRANCH_005", "Không tìm thấy giờ hoạt động của chi nhánh"),
    /** Giờ hoạt động cho ngày này đã tồn tại. */
    BRANCH_006("BRANCH_006", "Giờ hoạt động cho ngày này đã tồn tại"),
    /** Giờ mở cửa phải trước giờ đóng cửa. */
    BRANCH_007("BRANCH_007", "Giờ mở cửa phải trước giờ đóng cửa"),
    /** Không tìm thấy cấu hình bán sản phẩm tại chi nhánh. */
    BRANCH_008("BRANCH_008", "Không tìm thấy cấu hình bán sản phẩm tại chi nhánh"),
    /** Cấu hình bán sản phẩm tại chi nhánh đã tồn tại. */
    BRANCH_009("BRANCH_009", "Cấu hình bán sản phẩm tại chi nhánh đã tồn tại"),
    /** Không tìm thấy cấu hình bán topping tại chi nhánh. */
    BRANCH_010("BRANCH_010", "Không tìm thấy cấu hình bán topping tại chi nhánh"),
    /** Cấu hình bán topping tại chi nhánh đã tồn tại. */
    BRANCH_011("BRANCH_011", "Cấu hình bán topping tại chi nhánh đã tồn tại"),
    /** Thời gian bắt đầu phải trước thời gian kết thúc. */
    BRANCH_012("BRANCH_012", "Thời gian bắt đầu phải trước thời gian kết thúc"),
    /** Chi nhánh hiện không trong giờ hoạt động. */
    BRANCH_013("BRANCH_013", "Chi nhánh hiện không trong giờ hoạt động"),

    /** Không tìm thấy danh mục. */
    CATEGORY_001("CATEGORY_001", "Không tìm thấy danh mục"),
    /** Mã danh mục đã tồn tại. */
    CATEGORY_002("CATEGORY_002", "Mã danh mục đã tồn tại"),
    /** Danh mục đã ngừng hoạt động. */
    CATEGORY_003("CATEGORY_003", "Danh mục đã ngừng hoạt động"),

    /** Không tìm thấy topping. */
    TOPPING_001("TOPPING_001", "Không tìm thấy topping"),
    /** Mã topping đã tồn tại. */
    TOPPING_002("TOPPING_002", "Mã topping đã tồn tại"),
    /** Topping đã ngừng hoạt động. */
    TOPPING_003("TOPPING_003", "Topping đã ngừng hoạt động"),
    /** Không tìm thấy topping của sản phẩm. */
    TOPPING_004("TOPPING_004", "Không tìm thấy topping của sản phẩm"),
    /** Topping của sản phẩm đã tồn tại. */
    TOPPING_005("TOPPING_005", "Topping của sản phẩm đã tồn tại"),
    /** Topping của sản phẩm đã ngừng hoạt động. */
    TOPPING_006("TOPPING_006", "Topping của sản phẩm đã ngừng hoạt động"),
    /** Topping này không thuộc sản phẩm đã chọn. */
    TOPPING_007("TOPPING_007", "Topping này không thuộc sản phẩm đã chọn"),
    /** Topping đang ngừng bán tại chi nhánh đã chọn. */
    TOPPING_008("TOPPING_008", "Topping hiện không bán tại chi nhánh đã chọn"),

    /** Không tìm thấy sản phẩm. */
    PRODUCT_001("PRODUCT_001", "Không tìm thấy sản phẩm"),
    /** Mã sản phẩm đã tồn tại. */
    PRODUCT_002("PRODUCT_002", "Mã sản phẩm đã tồn tại"),
    /** Không tìm thấy phạm vi sản phẩm. */
    PRODUCT_003("PRODUCT_003", "Không tìm thấy phạm vi sản phẩm"),
    /** Không tìm thấy danh mục sản phẩm. */
    PRODUCT_004("PRODUCT_004", "Không tìm thấy danh mục sản phẩm"),
    /** Sản phẩm đã ngừng hoạt động. */
    PRODUCT_005("PRODUCT_005", "Sản phẩm đã ngừng hoạt động"),
    /** Danh mục không thuộc phạm vi sản phẩm. */
    PRODUCT_006("PRODUCT_006", "Danh mục không thuộc phạm vi sản phẩm"),
    /** Không tìm thấy biến thể sản phẩm. */
    PRODUCT_007("PRODUCT_007", "Không tìm thấy biến thể sản phẩm"),
    /** Mã biến thể sản phẩm đã tồn tại. */
    PRODUCT_008("PRODUCT_008", "Mã biến thể sản phẩm đã tồn tại"),
    /** Biến thể sản phẩm đã ngừng hoạt động. */
    PRODUCT_009("PRODUCT_009", "Biến thể sản phẩm đã ngừng hoạt động"),
    /** Biến thể này không thuộc sản phẩm đã chọn. */
    PRODUCT_010("PRODUCT_010", "Biến thể này không thuộc sản phẩm đã chọn"),
    /** Sản phẩm đang ngừng bán tại chi nhánh đã chọn. */
    PRODUCT_011("PRODUCT_011", "Sản phẩm hiện không bán tại chi nhánh đã chọn"),

    /** Không tìm thấy tồn kho trong ngày. */
    DAILY_STOCK_001("DAILY_STOCK_001", "Không tìm thấy tồn kho trong ngày"),
    /** Số lượng tồn trong ngày không hợp lệ. */
    DAILY_STOCK_002("DAILY_STOCK_002", "Số lượng tồn trong ngày không hợp lệ"),
    /** Số lượng tồn trong ngày không đủ. */
    DAILY_STOCK_003("DAILY_STOCK_003", "Số lượng tồn trong ngày không đủ"),
    /** Thông tin giữ tồn kho không hợp lệ. */
    DAILY_STOCK_004("DAILY_STOCK_004", "Thông tin giữ tồn kho không hợp lệ"),

    /** Không tìm thấy đơn hàng. */
    ORDER_001("ORDER_001", "Không tìm thấy đơn hàng"),
    /** Đơn hàng đã hết hạn và bị tự động từ chối. */
    ORDER_002("ORDER_002", "Đơn hàng đã hết hạn và bị tự động từ chối"),
    /** Đơn hàng không còn ở trạng thái chờ xác nhận. */
    ORDER_003("ORDER_003", "Đơn hàng không còn ở trạng thái chờ xác nhận"),
    /** Giá trong giỏ khác giá hiện tại của chi nhánh. */
    ORDER_004("ORDER_004", "Giá món vừa thay đổi. Vui lòng kiểm tra lại giỏ hàng trước khi đặt"),
    /** Thao tác với đơn hàng không hợp lệ, lý do nằm trong thông điệp của ngoại lệ. */
    ORDER_005("ORDER_005", "Không thể thực hiện thao tác với đơn hàng"),

    /** Cổng thanh toán đang tạm thời không khả dụng. */
    PAYMENT_001("PAYMENT_001", "Cổng thanh toán đang tạm thời không khả dụng"),

    /** Không tìm thấy voucher. */
    VOUCHER_001("VOUCHER_001", "Không tìm thấy voucher"),
    /** Mã voucher đã tồn tại. */
    VOUCHER_002("VOUCHER_002", "Mã voucher đã tồn tại"),
    /** Khoảng thời gian áp dụng voucher không hợp lệ. */
    VOUCHER_003("VOUCHER_003", "Khoảng thời gian áp dụng voucher không hợp lệ"),
    /** Quy tắc giảm giá của voucher không hợp lệ. */
    VOUCHER_004("VOUCHER_004", "Quy tắc giảm giá của voucher không hợp lệ"),
    /** Không thể xóa voucher vì đã có lịch sử sử dụng. */
    VOUCHER_005("VOUCHER_005", "Không thể xóa voucher vì đã có lịch sử sử dụng"),
    /** Trạng thái voucher không hợp lệ. */
    VOUCHER_006("VOUCHER_006", "Trạng thái voucher không hợp lệ"),
    /** Phạm vi chi nhánh của voucher không hợp lệ. */
    VOUCHER_007("VOUCHER_007", "Phạm vi chi nhánh của voucher không hợp lệ"),

    /** Định dạng tệp chưa được hỗ trợ cho loại báo cáo đã chọn. */
    REPORT_001("REPORT_001", "Định dạng tệp chưa được hỗ trợ cho loại báo cáo đã chọn"),
    /** File báo cáo chưa sẵn sàng. */
    REPORT_002("REPORT_002", "File báo cáo chưa sẵn sàng"),
    /** Không tìm thấy job báo cáo. */
    REPORT_003("REPORT_003", "Không tìm thấy job báo cáo"),
    /** fromDate phải nhỏ hơn hoặc bằng toDate. */
    REPORT_004("REPORT_004", "fromDate phải nhỏ hơn hoặc bằng toDate"),
    /** Ngày bắt đầu không được nằm trong tương lai. */
    REPORT_005("REPORT_005", "Ngày bắt đầu không được nằm trong tương lai"),
    /** Ngày kết thúc không được nằm trong tương lai. */
    REPORT_006("REPORT_006", "Ngày kết thúc không được nằm trong tương lai"),
    /** Khoảng ngày báo cáo không được vượt quá 366 ngày. */
    REPORT_007("REPORT_007", "Khoảng ngày báo cáo không được vượt quá 366 ngày"),
    /** Báo cáo đồng bộ vượt giới hạn an toàn. */
    REPORT_008("REPORT_008", "Báo cáo có hơn 1.000 dòng. Vui lòng chọn xử lý nền"),
    /** Bộ lọc báo cáo không hợp lệ. */
    REPORT_009("REPORT_009", "Bộ lọc báo cáo không hợp lệ"),

    /** Không tìm thấy phòng chat. */
    CHAT_001("CHAT_001", "Không tìm thấy phòng chat"),
    /** Bạn không có quyền truy cập phòng chat này. */
    CHAT_002("CHAT_002", "Bạn không có quyền truy cập phòng chat này"),
    /** Nội dung tin nhắn không được để trống. */
    CHAT_003("CHAT_003", "Nội dung tin nhắn không được để trống"),
    /** Người gửi tin nhắn không hợp lệ. */
    CHAT_004("CHAT_004", "Người gửi tin nhắn không hợp lệ"),

    /** Thông tin chấm công không hợp lệ. */
    ATTENDANCE_400("ATTENDANCE_400", "Thông tin chấm công không hợp lệ"),
    /** Không tìm thấy dữ liệu chấm công hoặc lương. */
    ATTENDANCE_404("ATTENDANCE_404", "Không tìm thấy dữ liệu chấm công hoặc lương"),
    /** Trạng thái chấm công hoặc lương không cho phép thao tác. */
    ATTENDANCE_409("ATTENDANCE_409", "Trạng thái chấm công hoặc lương không cho phép thao tác"),

    /** Thông tin đối soát hoặc chốt quỹ không hợp lệ. */
    RECONCILIATION_400("RECONCILIATION_400", "Thông tin chốt quỹ không hợp lệ"),
    /** Không tìm thấy phiếu chốt quỹ. */
    RECONCILIATION_404("RECONCILIATION_404", "Không tìm thấy phiếu chốt quỹ"),
    /** Phiếu hoặc giao dịch đã thay đổi nên chưa thể thao tác. */
    RECONCILIATION_409("RECONCILIATION_409", "Trạng thái phiếu chốt quỹ không cho phép thao tác");

    private final String code;
    private final String message;

    /**
     * Khởi tạo lỗi với thông tin để xây dựng phản hồi hoặc truy vết.
     *
     * @param code mã
     * @param message thông báo
     */
    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * Trả về mã.
     *
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    public String getCode() {
        return code;
    }

    /**
     * Trả về thông báo.
     *
     * @return thông báo
     */
    public String getMessage() {
        return message;
    }
}
