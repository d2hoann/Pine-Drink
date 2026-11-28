package com.hoandev.pinedrink.exception;
import java.time.LocalDateTime;

/** Dữ liệu phản hồi lỗi, gồm mã lỗi, thông điệp và lỗi theo trường nếu có. */
public class ErrorResponse {
    private boolean success;
    private String errorCode;
    private String message;
    private Object errors;
    private Integer retryAfter;
    private String traceId;
    private LocalDateTime timestamp;

    /**
     * Khởi tạo lỗi với thông tin để xây dựng phản hồi hoặc truy vết.
     *
     * @param success cờ xử lý thành công
     * @param message thông báo
     * @param errors chi tiết lỗi
     * @param retryAfter thời gian đề nghị chờ trước khi thử lại
     * @param traceId mã theo dõi yêu cầu
     * @param timestamp thời điểm tạo phản hồi
     */
    public ErrorResponse(boolean success, String message, Object errors, Integer retryAfter, String traceId, LocalDateTime timestamp) {
        this.success = success;
        this.message = message;
        this.errors = errors;
        this.retryAfter = retryAfter;
        this.traceId = traceId;
        this.timestamp = timestamp;
    }

    /**
     * Tạo đối tượng lỗi API từ các giá trị đầu vào.
     *
     * @param errorCode mã lỗi
     * @return lỗi API sau khi xử lý
     */
    public static ErrorResponse of(ErrorCode errorCode) {
        return new ErrorResponse(false, errorCode.getMessage(), null, null, null, LocalDateTime.now());
    }

    /**
     * Tạo đối tượng lỗi API từ các giá trị đầu vào.
     *
     * @param errorCode mã lỗi
     * @param message thông báo
     * @return lỗi API sau khi xử lý
     */
    public static ErrorResponse of(ErrorCode errorCode, String message) {
        return new ErrorResponse(false, message, null, null, null, LocalDateTime.now());
    }

    /**
     * Kiểm tra cờ xử lý thành công.
     *
     * @return {@code true} nếu xử lý thành công
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Đặt cờ xử lý thành công.
     *
     * @param success cờ xử lý thành công
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Trả về mã lỗi.
     *
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Đặt mã lỗi.
     *
     * @param errorCode mã lỗi
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * Trả về thông báo.
     *
     * @return thông báo
     */
    public String getMessage() {
        return message;
    }

    /**
     * Đặt thông báo.
     *
     * @param message thông báo
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Trả về chi tiết lỗi.
     *
     * @return giá trị kiểu {@code Object} dùng cho bước xử lý tiếp theo
     */
    public Object getErrors() {
        return errors;
    }

    /**
     * Đặt chi tiết lỗi.
     *
     * @param errors chi tiết lỗi
     */
    public void setErrors(Object errors) {
        this.errors = errors;
    }

    /**
     * Trả về thời gian đề nghị chờ trước khi thử lại.
     *
     * @return thời gian chờ được đề nghị trước khi thử lại
     */
    public Integer getRetryAfter() {
        return retryAfter;
    }

    /**
     * Đặt thời gian đề nghị chờ trước khi thử lại.
     *
     * @param retryAfter thời gian đề nghị chờ trước khi thử lại
     */
    public void setRetryAfter(Integer retryAfter) {
        this.retryAfter = retryAfter;
    }

    /**
     * Trả về mã theo dõi yêu cầu.
     *
     * @return mã theo dõi yêu cầu
     */
    public String getTraceId() {
        return traceId;
    }

    /**
     * Đặt mã theo dõi yêu cầu.
     *
     * @param traceId mã theo dõi yêu cầu
     */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /**
     * Trả về thời điểm tạo phản hồi.
     *
     * @return thời điểm tạo phản hồi lỗi
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Đặt thời điểm tạo phản hồi.
     *
     * @param timestamp thời điểm tạo phản hồi
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /** Mô hình xử lý hoặc trả về thông tin lỗi theo trường dữ liệu. */
    public static class FieldError {
        private String field;
        private String message;

        /**
         * Khởi tạo lỗi với thông tin để xây dựng phản hồi hoặc truy vết.
         *
         * @param field tên trường
         * @param message thông báo
         */
        public FieldError(String field, String message) {
            this.field = field;
            this.message = message;
        }

        /**
         * Trả về tên trường.
         *
         * @return tên trường
         */
        public String getField() {
            return field;
        }

        /**
         * Đặt tên trường.
         *
         * @param field tên trường
         */
        public void setField(String field) {
            this.field = field;
        }

        /**
         * Trả về thông báo.
         *
         * @return thông báo
         */
        public String getMessage() {
            return message;
        }

        /**
         * Đặt thông báo.
         *
         * @param message thông báo
         */
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
