package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.utils.Constants;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Quy tắc chung về khoảng ngày của các báo cáo bán hàng. */
final class ReportDateRange {


    private ReportDateRange() {
    }

    /**
     * Từ chối khoảng ngày bị ngược, nằm trong tương lai hoặc quá dài.
     *
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     */
    static void validate(LocalDate fromDate, LocalDate toDate) {
        if (fromDate.isAfter(toDate)) {
            throw new BaseException(ErrorCode.REPORT_004);
        }
        if (fromDate.isAfter(LocalDate.now())) {
            throw new BaseException(ErrorCode.REPORT_005);
        }
        if (toDate.isAfter(LocalDate.now())) {
            throw new BaseException(ErrorCode.REPORT_006);
        }
        if (ChronoUnit.DAYS.between(fromDate, toDate) > Constants.MAX_REPORT_RANGE_DAYS) {
            throw new BaseException(ErrorCode.REPORT_007);
        }
    }

    /**
     * Định dạng khoảng ngày để in trên báo cáo.
     *
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     * @return khoảng ngày theo dạng dd/MM/yyyy
     */
    static String format(LocalDate fromDate, LocalDate toDate) {
        return fromDate.format(Constants.DATE_FORMAT) + " - " + toDate.format(Constants.DATE_FORMAT);
    }
}
