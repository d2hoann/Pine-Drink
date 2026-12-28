package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodOverviewResponse;
import com.hoandev.pinedrink.entity.Account;
import com.hoandev.pinedrink.entity.AttendanceEmployee;
import com.hoandev.pinedrink.entity.AttendanceEmployeeRate;
import com.hoandev.pinedrink.entity.AttendanceEntry;
import com.hoandev.pinedrink.entity.AttendancePeriod;
import com.hoandev.pinedrink.entity.AttendanceShift;
import com.hoandev.pinedrink.entity.AttendanceSymbol;
import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.Payroll;
import com.hoandev.pinedrink.entity.PayrollLine;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceShiftRequest;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceAccountResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceBranchResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceEmployeeResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceEntryResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceRateResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceShiftResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceSummaryResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceSymbolResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollLineResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollResponse;
import com.hoandev.pinedrink.repository.result.AttendanceSummaryResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Chuyển dữ liệu cấu hình, chấm công và bảng lương sang phản hồi API, đồng thời ánh xạ dòng lương được sinh từ
 * bảng tổng hợp.
 */
@Component
public class AttendancePayrollMapper {

    /**
     * Ánh xạ dữ liệu chi nhánh trong phân hệ chấm công và lương sang cấu trúc phản hồi của API.
     *
     * @param branch chi nhánh
     * @param permissions các mã quyền đang có hiệu lực
     * @return chi nhánh trong phân hệ chấm công và lương sau khi xử lý
     */
    public AttendanceBranchResponse toBranchResponse(Branch branch, List<String> permissions) {
        return new AttendanceBranchResponse(branch.getId(), branch.getCode(), branch.getName(),
                branch.getTimezone(), permissions);
    }

    /**
     * Ánh xạ dữ liệu tài khoản có thể gán làm nhân viên chấm công sang cấu trúc phản hồi của API.
     *
     * @param account tài khoản
     * @return tài khoản có thể gán làm nhân viên chấm công sau khi xử lý
     */
    public AttendanceAccountResponse toAccountResponse(Account account) {
        return new AttendanceAccountResponse(account.getId(), account.getFullName());
    }

    /**
     * Ánh xạ dữ liệu nhân viên chấm công sang cấu trúc phản hồi của API.
     *
     * @param employee nhân viên
     * @return nhân viên chấm công sau khi xử lý
     */
    public AttendanceEmployeeResponse toEmployeeResponse(AttendanceEmployee employee) {
        Account account = employee.getAccount();
        return new AttendanceEmployeeResponse(employee.getId(), account.getId(), account.getFullName(),
                employee.getExternalCode());
    }

    /**
     * Ánh xạ dữ liệu ca làm việc sang cấu trúc phản hồi của API.
     *
     * @param shift ca làm được áp dụng
     * @return ca làm việc sau khi xử lý
     */
    public AttendanceShiftResponse toShiftResponse(AttendanceShift shift) {
        return new AttendanceShiftResponse(shift.getId(), shift.getCode(), shift.getName(), shift.getExternalCode(),
                shift.getStartTime(), shift.getEndTime(), shift.getStandardBreakMinutes(), shift.getGraceMinutes(),
                shift.getOvertimeThresholdMinutes() == null ? null : shift.getOvertimeThresholdMinutes().intValue(),
                shift.getOvertimePercent());
    }

    /**
     * Ánh xạ dữ liệu ký hiệu chấm công theo buổi sang cấu trúc phản hồi của API.
     *
     * @param symbol ký hiệu công đã tra cứu
     * @return ký hiệu chấm công theo buổi sau khi xử lý
     */
    public AttendanceSymbolResponse toSymbolResponse(AttendanceSymbol symbol) {
        return new AttendanceSymbolResponse(symbol.getCode(), symbol.getName(), symbol.getSessionUnits(),
                symbol.getPaidPercent(), symbol.isWorked(), symbol.isActive());
    }

    /**
     * Ánh xạ dữ liệu đơn giá lương theo giờ sang cấu trúc phản hồi của API.
     *
     * @param rate đơn giá theo giờ đã chọn
     * @return đơn giá lương theo giờ sau khi xử lý
     */
    public AttendanceRateResponse toRateResponse(AttendanceEmployeeRate rate) {
        return new AttendanceRateResponse(rate.getEmployee().getId(), rate.getEffectiveMonth(), rate.getHourlyRate());
    }

    /**
     * Ánh xạ dữ liệu kỳ chấm công sang cấu trúc phản hồi của API.
     *
     * @param period kỳ chấm công
     * @return kỳ chấm công sau khi xử lý
     */
    public AttendancePeriodResponse toPeriodResponse(AttendancePeriod period) {
        return new AttendancePeriodResponse(period.getId(), period.getBranch().getId(), period.getPeriodMonth(),
                period.getStatus(), period.getClosedAt(), nameOf(period.getClosedByAccount()));
    }

    /**
     * Ánh xạ kỳ công thành một dòng trong danh sách.
     *
     * @param period kỳ chấm công
     * @param attendance số liệu công, rỗng nếu không được xem
     * @param payroll bảng lương của kỳ, rỗng nếu chưa có hoặc không được xem
     * @return dòng danh sách kỳ công
     */
    public AttendancePeriodOverviewResponse toPeriodOverview(
            AttendancePeriod period, AttendancePeriodOverviewResponse.AttendanceTotals attendance,
            AttendancePeriodOverviewResponse.PayrollTotals payroll) {
        return new AttendancePeriodOverviewResponse(period.getId(), period.getBranch().getId(), period.getBranch().getCode(),
                period.getBranch().getName(), period.getPeriodMonth(), period.getStatus(), period.getClosedAt(),
                nameOf(period.getClosedByAccount()), attendance, payroll);
    }

    /**
     * Ánh xạ bảng lương cùng số tiền phải trả và đã trả.
     *
     * @param payroll bảng lương
     * @param employees số nhân viên trong bảng lương
     * @param total tổng tiền phải trả
     * @param paid tổng tiền đã trả
     * @return số liệu bảng lương của kỳ
     */
    public AttendancePeriodOverviewResponse.PayrollTotals toPayrollTotals(
            Payroll payroll, long employees, BigDecimal total, BigDecimal paid) {
        return new AttendancePeriodOverviewResponse.PayrollTotals(payroll.getId(), payroll.getStatus(), payroll.getConfirmedAt(),
                nameOf(payroll.getConfirmedByAccount()), employees, total, paid);
    }

    /**
     * Ánh xạ dữ liệu dòng chấm công của nhân viên theo ngày và ca sang cấu trúc phản hồi của API.
     *
     * @param entry dòng công đang xử lý
     * @return dòng chấm công của nhân viên theo ngày và ca sau khi xử lý
     */
    public AttendanceEntryResponse toEntryResponse(AttendanceEntry entry) {
        AttendanceEmployee employee = entry.getEmployee();
        AttendanceShift shift = entry.getShift();
        return new AttendanceEntryResponse(entry.getId(), employee.getId(), employee.getAccount().getFullName(),
                employee.getExternalCode(), shift.getId(), shift.getName(), entry.getWorkDate(), entry.getInTime(),
                entry.getOutTime(), entry.getBreakMinutes(), entry.getWorkMinutes(), entry.getStatus(),
                entry.getSource(), entry.getCorrectionReason(), nameOf(entry.getUpdatedByAccount()), entry.getUpdatedAt(),
                entry.getMode(), entry.getSymbolCode(), entry.getSymbolName(), entry.getSessionUnits(),
                entry.getPaidMinutes(), entry.getLateMinutes(), entry.getEarlyMinutes(), entry.getOvertimeMinutes());
    }

    /**
     * Ánh xạ thông tin tóm tắt chấm công và tính lương để hiển thị trong danh sách.
     *
     * @param summary dữ liệu tổng hợp được ánh xạ
     * @return tổng hợp công theo nhân viên sau khi xử lý
     */
    public AttendanceSummaryResponse toSummaryResponse(AttendanceSummaryResult summary) {
        return new AttendanceSummaryResponse(summary.getEmployeeId(), summary.getEmployeeName(), summary.getExternalCode(),
                Math.toIntExact(summary.getWorkedShifts()), Math.toIntExact(summary.getAbsentShifts()),
                Math.toIntExact(summary.getWorkMinutes()), summary.getSessionUnits(), Math.toIntExact(summary.getHourlyMinutes()),
                Math.toIntExact(summary.getPaidMinutes()), Math.toIntExact(summary.getLateMinutes()),
                Math.toIntExact(summary.getEarlyMinutes()), Math.toIntExact(summary.getOvertimeMinutes()));
    }

    /**
     * Ánh xạ dữ liệu bảng lương sang cấu trúc phản hồi của API.
     *
     * @param payroll bảng lương
     * @param lines danh sách dòng của kết quả
     * @return bảng lương sau khi xử lý
     */
    public PayrollResponse toPayrollResponse(Payroll payroll, List<PayrollLine> lines) {
        List<PayrollLineResponse> responses = lines.stream().map(this::toPayrollLineResponse).toList();
        BigDecimal total = responses.stream().map(PayrollLineResponse::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PayrollResponse(payroll.getId(), payroll.getPeriod().getId(), payroll.getStatus(),
                payroll.getConfirmedAt(), nameOf(payroll.getConfirmedByAccount()), responses, total);
    }

    /**
     * Ánh xạ cấu hình ca vào dòng chấm công để lưu lại điều kiện tính của lần ghi.
     *
     * @param shift ca làm được áp dụng
     * @param request dữ liệu để lưu ca làm việc
     * @param code mã
     * @param externalCode mã chấm công bên nguồn
     */
    public void updateShift(AttendanceShift shift, SaveAttendanceShiftRequest request, String code, String externalCode) {
        shift.setCode(code);
        shift.setName(request.getName().trim());
        shift.setExternalCode(externalCode);
        shift.setStartTime(request.getStartTime());
        shift.setEndTime(request.getEndTime());
        shift.setStandardBreakMinutes((short) request.getStandardBreakMinutes());
        shift.setGraceMinutes((short) request.getGraceMinutes());
        Integer threshold = request.getOvertimeThresholdMinutes();
        shift.setOvertimeThresholdMinutes(threshold == null ? null : threshold.shortValue());
        shift.setOvertimePercent((short) request.getOvertimePercent());
    }

    /**
     * Chuyển giá trị sang kiểu PayrollLine.
     *
     * @param payroll bảng lương
     * @param employee nhân viên
     * @param summary dữ liệu tổng hợp được ánh xạ
     * @param rate đơn giá theo giờ đã chọn
     * @param workAmount số tiền lương công thường
     * @param overtimeAmount số tiền lương làm thêm
     * @return dòng lương của nhân viên sau khi xử lý
     */
    public PayrollLine toPayrollLine(Payroll payroll, AttendanceEmployee employee, AttendanceSummaryResult summary,
                                     BigDecimal rate, BigDecimal workAmount, BigDecimal overtimeAmount) {
        PayrollLine line = new PayrollLine();
        line.setPayroll(payroll);
        line.setEmployee(employee);
        line.setEmployeeName(summary.getEmployeeName());
        line.setEmployeeCode(summary.getExternalCode());
        line.setWorkMinutes(Math.toIntExact(summary.getWorkMinutes()));
        line.setPaidMinutes(Math.toIntExact(summary.getPaidMinutes()));
        line.setOvertimeMinutes(Math.toIntExact(summary.getOvertimeMinutes()));
        line.setHourlyRate(rate);
        line.setWorkAmount(workAmount);
        line.setOvertimeAmount(overtimeAmount);
        return line;
    }

    /**
     * Ánh xạ dữ liệu dòng lương của nhân viên sang cấu trúc phản hồi của API.
     *
     * @param line dòng dữ liệu cần chuyển đổi
     * @return dòng lương của nhân viên sau khi xử lý
     */
    private PayrollLineResponse toPayrollLineResponse(PayrollLine line) {
        return new PayrollLineResponse(line.getId(), line.getEmployee().getId(), line.getEmployeeName(),
                line.getEmployeeCode(), line.getWorkMinutes(), line.getHourlyRate(), line.getWorkAmount(),
                line.getAllowance(), line.total(),
                line.getPaidMinutes(), line.getOvertimeMinutes(), line.getOvertimeAmount());
    }

    /**
     * Lấy tên hiển thị từ đối tượng liên quan.
     *
     * @param account tài khoản
     * @return tên hiển thị từ đối tượng liên quan
     */
    private String nameOf(Account account) {
        return account == null ? null : account.getFullName();
    }
}
