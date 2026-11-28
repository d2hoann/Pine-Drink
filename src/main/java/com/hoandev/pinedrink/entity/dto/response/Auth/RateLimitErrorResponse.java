package com.hoandev.pinedrink.entity.dto.response.Auth;

import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Dữ liệu giới hạn tần suất lỗi API được trao đổi qua API. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RateLimitErrorResponse extends BaseResponse<Object> {

    /**
     * Số giây còn lại trước khi có thể thử lại
     */
    private Long retryAfter;

    /**
     * Số request tối đa được phép
     */
    private Integer limit;

    /**
     * Số request đã sử dụng
     */
    private Integer remaining;

    /**
     * Timestamp khi rate limit sẽ được reset (Unix timestamp)
     */
    private Long resetTime;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param code mã
     * @param message thông báo
     * @param retryAfter thời gian đề nghị chờ trước khi thử lại
     * @param limit số kết quả tối đa
     * @param remaining số lượt hoặc số lượng còn lại
     * @param resetTime thời điểm đặt lại hạn mức
     */
    public RateLimitErrorResponse(String code, String message, Long retryAfter, Integer limit, Integer remaining, Long resetTime) {
        super(false, code, message, LocalDateTime.now(), null, null);
        this.retryAfter = retryAfter;
        this.limit = limit;
        this.remaining = remaining;
        this.resetTime = resetTime;
    }
}