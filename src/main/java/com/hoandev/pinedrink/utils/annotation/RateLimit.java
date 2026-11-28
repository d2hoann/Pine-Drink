package com.hoandev.pinedrink.utils.annotation;

import com.hoandev.pinedrink.entity.enums.RateLimitType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Đánh dấu phương thức API cần áp dụng giới hạn tần suất. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    /**
     * Chỉ định khóa logic để phân biệt nhóm giới hạn.
     *
     * @return khóa để phân nhóm bộ đếm
     */
    String key();
    /**
     * Chỉ định số lượt tối đa được phép trong cửa sổ thời gian.
     *
     * @return số lượt tối đa trong một cửa sổ
     */
    long limit() default 10;
    /**
     * Chỉ định thời lượng của cửa sổ giới hạn.
     *
     * @return thời lượng cửa sổ giới hạn tính theo giây
     */
    long duration() default 60;
    /**
     * Chỉ định tiêu chí để tách giới hạn giữa các yêu cầu.
     *
     * @return tiêu chí tách nhóm giới hạn
     */
    RateLimitType type() default RateLimitType.IP;
    /**
     * Chỉ định việc từ chối yêu cầu khi không xác định được hạn mức.
     *
     * @return {@code true} nếu điều kiện kiểm tra được đáp ứng
     */
    boolean failClosed() default false;
}
