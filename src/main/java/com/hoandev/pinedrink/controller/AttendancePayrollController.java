package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodOverviewResponse;
import org.springframework.web.bind.annotation.ModelAttribute;
import com.hoandev.pinedrink.entity.dto.request.Attendance.PeriodListRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.CreateAttendancePeriodRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.RecordPayrollPaymentRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceEmployeeRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceEntryRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceRateRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceShiftRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceSymbolRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.UpdatePayrollAllowanceRequest;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceBranchResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceImportResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceMonthResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceSetupResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollPaymentResponse;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import com.hoandev.pinedrink.security.UserPrincipal;
import com.hoandev.pinedrink.service.AttendancePayrollService;
import com.hoandev.pinedrink.utils.Constants;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Cung cấp API thiết lập, chấm công, nhập Excel và tính lương theo phạm vi quyền tại chi nhánh. */
@RestController
@RequestMapping("/api/v1/attendance-payroll")
public class AttendancePayrollController {
    private static final String VIEW = "hasAnyAuthority('PERM_ATTENDANCE_VIEW', 'PERM_ATTENDANCE_MANAGE', 'PERM_PAYROLL_VIEW', 'PERM_PAYROLL_MANAGE')";
    private static final String ATTENDANCE = "hasAuthority('PERM_ATTENDANCE_MANAGE')";
    private static final String PAYROLL = "hasAuthority('PERM_PAYROLL_MANAGE')";
    private static final String PAYROLL_READ = "hasAnyAuthority('PERM_PAYROLL_VIEW', 'PERM_PAYROLL_MANAGE')";
    private static final MediaType XLSX = MediaType.parseMediaType(Constants.XLSX_CONTENT_TYPE);

    private final AttendancePayrollService attendancePayrollService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu chấm công và tính lương.
     *
     * @param attendancePayrollService dịch vụ chấm công và tính lương được sử dụng
     */
    public AttendancePayrollController(AttendancePayrollService attendancePayrollService) {
        this.attendancePayrollService = attendancePayrollService;
    }

    /**
     * Liệt kê chi nhánh mà người thao tác có quyền xem công hoặc lương.
     *
     * @param user người dùng
     * @return phản hồi HTTP chứa danh sách chi nhánh trong phân hệ chấm công và lương
     */
    @GetMapping("/branches")
    @PreAuthorize(VIEW)
    public ResponseEntity<BaseResponse<List<AttendanceBranchResponse>>> branches(
            @AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(BaseResponse.success(attendancePayrollService.branches(user.getId())));
    }

    /**
     * Lấy nhân viên, ca, ký hiệu và đơn giá được phép xem tại chi nhánh.
     *
     * @param user người dùng
     * @param branchId định danh chi nhánh
     * @return phản hồi HTTP chứa kết quả thiết lập chấm công và lương của chi nhánh
     */
    @GetMapping("/setup")
    @PreAuthorize(VIEW)
    public ResponseEntity<BaseResponse<AttendanceSetupResponse>> setup(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam String branchId) {
        return ResponseEntity.ok(BaseResponse.success(attendancePayrollService.setup(user.getId(), branchId)));
    }

    /**
     * Đọc một trang danh sách bảng theo tháng cùng số liệu công và lương được phép xem.
     *
     * @param user người dùng
     * @param request loại danh sách, bộ lọc và trang cần đọc
     * @return phản hồi HTTP chứa trang danh sách, mới nhất trước
     */
    @GetMapping("/periods")
    @PreAuthorize(VIEW)
    public ResponseEntity<BaseResponse<PageResponse<AttendancePeriodOverviewResponse>>> periods(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @ModelAttribute PeriodListRequest request) {
        return ResponseEntity.ok(BaseResponse.success(attendancePayrollService.periods(user.getId(), request)));
    }

    /**
     * Lấy kỳ công, bảng công và bảng lương được phép xem trong tháng của chi nhánh.
     *
     * @param user người dùng
     * @param branchId định danh chi nhánh
     * @param month tháng cần xử lý theo định dạng {@code yyyy-MM}
     * @return phản hồi HTTP chứa kết quả dữ liệu chấm công và lương theo tháng
     */
    @GetMapping("/month")
    @PreAuthorize(VIEW)
    public ResponseEntity<BaseResponse<AttendanceMonthResponse>> month(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam String branchId,
            @RequestParam String month) {
        return ResponseEntity.ok(BaseResponse.success(attendancePayrollService.month(user.getId(), branchId, month)));
    }

    /**
     * Gán hoặc cập nhật mã chấm công cho tài khoản nhân viên tại chi nhánh.
     *
     * @param user người dùng
     * @param request dữ liệu để lưu nhân viên chấm công
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @PutMapping("/employees")
    @PreAuthorize(ATTENDANCE)
    public ResponseEntity<BaseResponse<Void>> saveEmployee(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody SaveAttendanceEmployeeRequest request) {
        attendancePayrollService.saveEmployee(user.getId(), request);
        return ResponseEntity.ok(BaseResponse.success(null));
    }

    /**
     * Lưu khung giờ, thời gian nghỉ, dung sai và thiết lập tăng ca của ca làm.
     *
     * @param user người dùng
     * @param request dữ liệu để lưu ca làm việc
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @PutMapping("/shifts")
    @PreAuthorize(ATTENDANCE)
    public ResponseEntity<BaseResponse<Void>> saveShift(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody SaveAttendanceShiftRequest request) {
        attendancePayrollService.saveShift(user.getId(), request);
        return ResponseEntity.ok(BaseResponse.success(null));
    }

    /**
     * Lưu đơn giá lương theo giờ của nhân viên từ tháng hiệu lực.
     *
     * @param user người dùng
     * @param request dữ liệu để lưu đơn giá lương theo giờ
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @PutMapping("/rates")
    @PreAuthorize(PAYROLL)
    public ResponseEntity<BaseResponse<Void>> saveRate(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody SaveAttendanceRateRequest request) {
        attendancePayrollService.saveRate(user.getId(), request);
        return ResponseEntity.ok(BaseResponse.success(null));
    }

    /**
     * Lưu ký hiệu theo buổi cùng số công quy đổi và tỷ lệ hưởng lương.
     *
     * @param user người dùng
     * @param request dữ liệu để lưu ký hiệu chấm công theo buổi
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @PutMapping("/symbols")
    @PreAuthorize(ATTENDANCE)
    public ResponseEntity<BaseResponse<Void>> saveSymbol(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody SaveAttendanceSymbolRequest request) {
        attendancePayrollService.saveSymbol(user.getId(), request);
        return ResponseEntity.ok(BaseResponse.success(null));
    }

    /**
     * Tạo kỳ công nếu chi nhánh chưa có kỳ công cho tháng yêu cầu.
     *
     * @param user người dùng
     * @param request dữ liệu để tạo kỳ chấm công
     * @return phản hồi HTTP chứa kết quả kỳ chấm công
     */
    @PostMapping("/periods")
    @PreAuthorize(ATTENDANCE)
    public ResponseEntity<BaseResponse<AttendancePeriodResponse>> createPeriod(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody CreateAttendancePeriodRequest request) {
        return ResponseEntity.ok(BaseResponse.success(attendancePayrollService.createPeriod(user.getId(), request)));
    }

    /**
     * Lưu dòng công thủ công trong kỳ còn mở và kiểm tra ca bị trùng.
     *
     * @param user người dùng
     * @param periodId định danh kỳ chấm công
     * @param request dữ liệu để lưu dòng chấm công của nhân viên theo ngày và ca
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @PutMapping("/periods/{periodId}/entries")
    @PreAuthorize(ATTENDANCE)
    public ResponseEntity<BaseResponse<Void>> saveEntry(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable String periodId,
            @Valid @RequestBody SaveAttendanceEntryRequest request) {
        attendancePayrollService.saveEntry(user.getId(), periodId, request);
        return ResponseEntity.ok(BaseResponse.success(null));
    }

    /**
     * Trả tệp Excel mẫu phù hợp với chế độ ghi nhận công.
     *
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @return tệp Excel mẫu ứng với chế độ đã chọn
     */
    @GetMapping("/import-template")
    @PreAuthorize(ATTENDANCE)
    public ResponseEntity<Resource> template(@RequestParam(defaultValue = "HOUR") AttendanceMode mode) {
        Resource template = attendancePayrollService.importTemplate(mode);
        ContentDisposition attachment = ContentDisposition.attachment().filename(template.getFilename()).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, attachment.toString())
                .contentType(XLSX)
                .body(template);
    }

    /**
     * Đối chiếu từng dòng trong tệp Excel với kỳ công để người dùng xem kết quả trước khi nhập.
     *
     * @param user người dùng
     * @param periodId định danh kỳ chấm công
     * @param file tệp Excel chấm công cần kiểm tra
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @return kết quả theo từng dòng cùng số lượng nhập, bỏ qua hoặc lỗi
     */
    @PostMapping(value = "/periods/{periodId}/imports/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(ATTENDANCE)
    public ResponseEntity<BaseResponse<AttendanceImportResponse>> preview(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable String periodId,
            @RequestParam MultipartFile file,
            @RequestParam(defaultValue = "HOUR") AttendanceMode mode) {
        return ResponseEntity.ok(BaseResponse.success(attendancePayrollService.importFile(user.getId(), periodId, file, mode, false)));
    }

    /**
     * Kiểm tra lại tệp và ghi dữ liệu chấm công khi không còn dòng lỗi.
     *
     * @param user người dùng
     * @param periodId định danh kỳ chấm công
     * @param file tệp Excel chấm công cần kiểm tra
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @return kết quả theo từng dòng cùng số lượng nhập, bỏ qua hoặc lỗi
     */
    @PostMapping(value = "/periods/{periodId}/imports/confirm", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(ATTENDANCE)
    public ResponseEntity<BaseResponse<AttendanceImportResponse>> confirmImport(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable String periodId,
            @RequestParam MultipartFile file,
            @RequestParam(defaultValue = "HOUR") AttendanceMode mode) {
        return ResponseEntity.ok(BaseResponse.success(attendancePayrollService.importFile(user.getId(), periodId, file, mode, true)));
    }

    /**
     * Chốt kỳ công để ngăn nhập hoặc sửa dữ liệu công trước khi tính lương.
     *
     * @param user người dùng
     * @param periodId định danh kỳ chấm công
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @PostMapping("/periods/{periodId}/close")
    @PreAuthorize(ATTENDANCE)
    public ResponseEntity<BaseResponse<Void>> closePeriod(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable String periodId) {
        attendancePayrollService.closePeriod(user.getId(), periodId);
        return ResponseEntity.ok(BaseResponse.success(null));
    }

    /**
     * Sinh bảng lương nháp cho kỳ đã chốt.
     *
     * @param user người dùng
     * @param periodId định danh kỳ chấm công
     * @return bảng lương của kỳ cùng các dòng lương tính theo nhân viên
     */
    @PostMapping("/periods/{periodId}/payroll")
    @PreAuthorize(PAYROLL)
    public ResponseEntity<BaseResponse<PayrollResponse>> generate(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable String periodId) {
        return ResponseEntity.ok(BaseResponse.success(attendancePayrollService.generate(user.getId(), periodId)));
    }

    /**
     * Cập nhật phụ cấp trên dòng lương khi bảng lương còn nháp.
     *
     * @param user người dùng
     * @param payrollId định danh bảng lương
     * @param lineId định danh dòng lương
     * @param request dữ liệu để cập nhật phụ cấp trên dòng lương
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @PutMapping("/payroll/{payrollId}/lines/{lineId}")
    @PreAuthorize(PAYROLL)
    public ResponseEntity<BaseResponse<Void>> setAllowance(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable String payrollId,
            @PathVariable String lineId,
            @Valid @RequestBody UpdatePayrollAllowanceRequest request) {
        attendancePayrollService.setAllowance(user.getId(), payrollId, lineId, request.getAmount());
        return ResponseEntity.ok(BaseResponse.success(null));
    }

    /**
     * Xác nhận bảng lương nháp của chi nhánh.
     *
     * @param user người dùng
     * @param payrollId định danh bảng lương
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @PostMapping("/payroll/{payrollId}/confirm")
    @PreAuthorize(PAYROLL)
    public ResponseEntity<BaseResponse<Void>> confirmPayroll(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable String payrollId) {
        attendancePayrollService.confirmPayroll(user.getId(), payrollId);
        return ResponseEntity.ok(BaseResponse.success(null));
    }

    @GetMapping("/payroll/{payrollId}/payments")
    @PreAuthorize(PAYROLL_READ)
    public ResponseEntity<BaseResponse<List<PayrollPaymentResponse>>> payrollPayments(
            @AuthenticationPrincipal UserPrincipal user, @PathVariable String payrollId) {
        return ResponseEntity.ok(BaseResponse.success(attendancePayrollService.payrollPayments(user.getId(), payrollId)));
    }

    @PostMapping("/payroll/{payrollId}/payments")
    @PreAuthorize(PAYROLL)
    public ResponseEntity<BaseResponse<Void>> recordPayrollPayment(
            @AuthenticationPrincipal UserPrincipal user, @PathVariable String payrollId,
            @Valid @RequestBody RecordPayrollPaymentRequest request) {
        attendancePayrollService.recordPayrollPayment(user.getId(), payrollId, request);
        return ResponseEntity.ok(BaseResponse.success(null));
    }
}
