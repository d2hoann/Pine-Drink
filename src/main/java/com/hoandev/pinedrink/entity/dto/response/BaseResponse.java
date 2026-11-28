package com.hoandev.pinedrink.entity.dto.response;

import java.time.Instant;
import java.util.List;

/**
 * Standard wrapper for API success and error responses.
 *
 * @param <T> response data type
 */
public class BaseResponse<T> {

    private boolean success;
    private String errorCode;
    private String message;
    private T data;
    private List<FieldError> fieldErrors;
    private Instant timestamp;

    /** Khởi tạo đối tượng với các giá trị được cung cấp. */
    public BaseResponse() {
    }

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param success cờ xử lý thành công
     * @param errorCode mã lỗi
     * @param message thông báo
     * @param data dữ liệu
     * @param fieldErrors lỗi theo từng trường
     * @param timestamp thời điểm tạo phản hồi
     */
    public BaseResponse(boolean success, String errorCode, String message, T data,
                        List<FieldError> fieldErrors, Instant timestamp) {
        this.success = success;
        this.errorCode = errorCode;
        this.message = message;
        this.data = data;
        this.fieldErrors = fieldErrors;
        this.timestamp = timestamp;
    }

    /**
     * Creates a successful response with the default message.
     *
     * @param <T> kiểu dữ liệu được bao hoặc ánh xạ
     * @param data dữ liệu trả về hoặc cấu trúc được đọc
     * @return phản hồi thành công chứa dữ liệu đã cung cấp
     */
    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(true, null, "Success", data, null, Instant.now());
    }

    /**
     * Creates a successful response with a custom message.
     *
     * @param <T> kiểu dữ liệu được bao hoặc ánh xạ
     * @param data dữ liệu trả về hoặc cấu trúc được đọc
     * @param message thông điệp trả cho bên gọi
     * @return phản hồi thành công chứa dữ liệu đã cung cấp
     */
    public static <T> BaseResponse<T> success(T data, String message) {
        return new BaseResponse<>(true, null, message, data, null, Instant.now());
    }

    /**
     * Creates an error response without field-level validation details.
     *
     * @param <T> kiểu dữ liệu được bao hoặc ánh xạ
     * @param errorCode mã lỗi nghiệp vụ
     * @param message thông điệp trả cho bên gọi
     * @return phản hồi lỗi chứa mã và thông điệp
     */
    public static <T> BaseResponse<T> error(String errorCode, String message) {
        return error(errorCode, message, null);
    }

    /**
     * Creates an error response with optional field-level validation details.
     *
     * @param <T> kiểu dữ liệu được bao hoặc ánh xạ
     * @param errorCode mã lỗi nghiệp vụ
     * @param message thông điệp trả cho bên gọi
     * @param fieldErrors lỗi kiểm tra theo trường dữ liệu
     * @return phản hồi lỗi chứa mã và thông điệp
     */
    public static <T> BaseResponse<T> error(String errorCode, String message, List<FieldError> fieldErrors) {
        return new BaseResponse<>(false, errorCode, message, null, fieldErrors, Instant.now());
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
     * Trả về dữ liệu.
     *
     * @return giá trị kiểu {@code T} dùng cho bước xử lý tiếp theo
     */
    public T getData() {
        return data;
    }

    /**
     * Đặt dữ liệu.
     *
     * @param data dữ liệu
     */
    public void setData(T data) {
        this.data = data;
    }

    /**
     * Trả về lỗi theo từng trường.
     *
     * @return danh sách Base thỏa các điều kiện yêu cầu
     */
    public List<FieldError> getFieldErrors() {
        return fieldErrors;
    }

    /**
     * Đặt lỗi theo từng trường.
     *
     * @param fieldErrors lỗi theo từng trường
     */
    public void setFieldErrors(List<FieldError> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }

    /**
     * Trả về thời điểm tạo phản hồi.
     *
     * @return thời điểm tạo phản hồi
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Đặt thời điểm tạo phản hồi.
     *
     * @param timestamp thời điểm tạo phản hồi
     */
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
