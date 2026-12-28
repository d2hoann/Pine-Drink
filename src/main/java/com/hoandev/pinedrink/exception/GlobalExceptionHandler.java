package com.hoandev.pinedrink.exception;

import java.util.Set;
import java.util.EnumSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Central exception handler that translates exceptions into consistent
 * {@link ErrorResponse} bodies across all controllers.
 * <p>
 * Each handler method maps a specific exception type to the appropriate
 * HTTP status and {@link ErrorCode}, producing a uniform error contract
 * for API consumers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    /** Các mã có thông điệp viết riêng cho người dùng, được trả nguyên văn để họ biết cần sửa gì. */
    private static final Set<ErrorCode> DETAILED_CODES = EnumSet.of(
            ErrorCode.ATTENDANCE_400, ErrorCode.ATTENDANCE_404, ErrorCode.ATTENDANCE_409, ErrorCode.ORDER_005,
            ErrorCode.RECONCILIATION_400, ErrorCode.RECONCILIATION_404, ErrorCode.RECONCILIATION_409);

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles {@code @Valid} validation failures from request body DTOs.
     * Collects all field-level constraint violations into the response.
     *
     * @param ex ngoại lệ gốc được chuyển thành phản hồi HTTP
     * @return phản hồi HTTP chứa mã lỗi và thông tin chẩn đoán phù hợp
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<ErrorResponse.FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorResponse.FieldError(error.getField(), error.getDefaultMessage()))
                .toList();
        return build(HttpStatus.BAD_REQUEST, ErrorCode.COM_001, ErrorCode.COM_001.getMessage(), errors, null);
    }

    /**
     * Tạo phản hồi lỗi khi nội dung HTTP không giải mã được theo kiểu yêu cầu.
     *
     * @param ex ngoại lệ được xử lý
     * @return phản hồi HTTP chứa kết quả lỗi API
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> handleInvalidRequestBody(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.COM_003, ErrorCode.COM_003.getMessage(), null, null);
    }

    /**
     * Handles explicit bad-request scenarios raised by the application.
     *
     * @param ex ngoại lệ gốc được chuyển thành phản hồi HTTP
     * @return phản hồi HTTP chứa mã lỗi và thông tin chẩn đoán phù hợp
     */
    @ExceptionHandler(BadRequestException.class)
    ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        return build(HttpStatus.BAD_REQUEST, errorCode, errorCode.getMessage(), null, null);
    }

    /**
     * Handles all other application-level exceptions.
     * The HTTP status is resolved dynamically from the error code prefix.
     *
     * @param ex ngoại lệ gốc được chuyển thành phản hồi HTTP
     * @return phản hồi HTTP chứa mã lỗi và thông tin chẩn đoán phù hợp
     */
    @ExceptionHandler(BaseException.class)
    ResponseEntity<ErrorResponse> handleBaseException(BaseException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        HttpStatus status = resolveHttpStatus(errorCode);
        String message = DETAILED_CODES.contains(errorCode) ? ex.getMessage() : errorCode.getMessage();
        return build(status, errorCode, message, null, null);
    }

    /**
     * Handles Spring Security authentication failures.
     *
     * @param ex ngoại lệ gốc được chuyển thành phản hồi HTTP
     * @return phản hồi HTTP chứa mã lỗi và thông tin chẩn đoán phù hợp
     */
    @ExceptionHandler({AuthenticationException.class})
    ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
        return build(HttpStatus.UNAUTHORIZED, ErrorCode.AUTH_001, ErrorCode.AUTH_001.getMessage(), null, null);
    }

    /**
     * Handles authorization failures (insufficient permissions).
     *
     * @param ex ngoại lệ gốc được chuyển thành phản hồi HTTP
     * @return phản hồi HTTP chứa mã lỗi và thông tin chẩn đoán phù hợp
     */
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ErrorResponse> handleForbidden(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, ErrorCode.AUTH_007, ErrorCode.AUTH_007.getMessage(), null, null);
    }

    /**
     * Fallback handler for any unhandled exception.
     * Returns a generic 500 Internal Server Error without exposing internals.
     *
     * @param ex ngoại lệ gốc được chuyển thành phản hồi HTTP
     * @return phản hồi HTTP chứa mã lỗi và thông tin chẩn đoán phù hợp
     */
    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> handleException(Exception ex) {
        // Ignore static resource not found exceptions (favicon, etc.)
        if (ex instanceof org.springframework.web.servlet.resource.NoResourceFoundException) {
            return null; // Let Spring handle it with 404
        }
        log.error("Unhandled exception", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.COM_002, ErrorCode.COM_002.getMessage(), null, null);
    }

    /**
     * Xác định mã trạng thái HTTP phù hợp với lỗi.
     *
     * @param errorCode mã lỗi
     * @return mã trạng thái HTTP được chọn cho lỗi
     */
    private HttpStatus resolveHttpStatus(ErrorCode errorCode) {
        if (errorCode == null) return HttpStatus.BAD_REQUEST;
        if (errorCode == ErrorCode.ATTENDANCE_404 || errorCode == ErrorCode.RECONCILIATION_404) return HttpStatus.NOT_FOUND;
        if (errorCode == ErrorCode.ATTENDANCE_409 || errorCode == ErrorCode.RECONCILIATION_409
                || errorCode == ErrorCode.COM_006) return HttpStatus.CONFLICT;
        String code = errorCode.getCode();
        if (code.startsWith("AUTH_")) {
            if (code.equals("AUTH_GOOGLE_004")) return HttpStatus.CONFLICT;
            if (code.equals("AUTH_007")) return HttpStatus.FORBIDDEN;
            if (code.equals("AUTH_008")) return HttpStatus.TOO_MANY_REQUESTS;
            return HttpStatus.UNAUTHORIZED;
        }
        if (code.equals("COM_005") || code.equals("ROLE_001") || code.equals("TIMESLOT_NOT_FOUND")
                || code.equals("ROOM_001") || code.equals("TEACHER_001")) {
            return HttpStatus.NOT_FOUND;
        }
        if (code.equals("PRODUCT_001") || code.equals("PRODUCT_003") || code.equals("PRODUCT_004") || code.equals("PRODUCT_007")) {
            return HttpStatus.NOT_FOUND;
        }
        if (code.equals("CATEGORY_001")) {
            return HttpStatus.NOT_FOUND;
        }
        if (code.equals("TOPPING_001") || code.equals("TOPPING_004")) {
            return HttpStatus.NOT_FOUND;
        }
        if (code.equals("RATE_001")) return HttpStatus.TOO_MANY_REQUESTS;
        if (code.startsWith("CFG_")) return HttpStatus.CONFLICT;
        if (code.equals("COM_002")) return HttpStatus.INTERNAL_SERVER_ERROR;
        return HttpStatus.BAD_REQUEST;
    }

    /**
     * Tạo đối tượng phản hồi Entity từ các giá trị đầu vào.
     *
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param errorCode mã lỗi
     * @param message thông báo
     * @param errors chi tiết lỗi
     * @param retryAfter thời gian đề nghị chờ trước khi thử lại
     * @return phản hồi HTTP chứa kết quả lỗi API
     */
    private ResponseEntity<ErrorResponse> build(HttpStatus status, ErrorCode errorCode, String message,
                                                List<ErrorResponse.FieldError> errors, Integer retryAfter) {
        ErrorResponse body = new ErrorResponse(false, message, errors, retryAfter, null, LocalDateTime.now());
        body.setErrorCode(errorCode != null ? errorCode.getCode() : null);
        return ResponseEntity.status(status).body(body);
    }
}
