package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodOverviewResponse;
import com.hoandev.pinedrink.entity.dto.request.Attendance.PeriodListRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.CreateAttendancePeriodRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.RecordPayrollPaymentRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceEmployeeRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceEntryRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceRateRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceShiftRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceSymbolRequest;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceBranchResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceImportResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceMonthResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceSetupResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollPaymentResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/** Quản lý thiết lập công, nhập và chốt kỳ chấm công, sinh và xác nhận bảng lương theo quyền tại chi nhánh. */
public interface AttendancePayrollService {

    /**
     * Liệt kê chi nhánh mà người thao tác có quyền xem công hoặc lương.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @return danh sách chi nhánh trong phân hệ chấm công và lương thỏa các điều kiện yêu cầu
     */
    List<AttendanceBranchResponse> branches(String actor);

    /**
     * Lấy nhân viên, ca, ký hiệu và đơn giá được phép xem tại chi nhánh.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param branchId định danh chi nhánh
     * @return thiết lập chấm công và lương của chi nhánh sau khi xử lý
     */
    AttendanceSetupResponse setup(String actor, String branchId);

    /**
     * Đọc một trang danh sách bảng theo tháng cùng số liệu công và lương theo quyền tại chi nhánh.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param request loại danh sách, bộ lọc và trang cần đọc
     * @return trang danh sách, mới nhất trước
     */
    PageResponse<AttendancePeriodOverviewResponse> periods(String actor, PeriodListRequest request);

    /**
     * Lấy kỳ công, bảng công và bảng lương được phép xem trong tháng của chi nhánh.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param branchId định danh chi nhánh
     * @param month tháng cần xử lý theo định dạng {@code yyyy-MM}
     * @return dữ liệu chấm công và lương theo tháng sau khi xử lý
     */
    AttendanceMonthResponse month(String actor, String branchId, String month);

    /**
     * Gán hoặc cập nhật mã chấm công cho tài khoản nhân viên tại chi nhánh.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param request dữ liệu để lưu nhân viên chấm công
     */
    void saveEmployee(String actor, SaveAttendanceEmployeeRequest request);

    /**
     * Lưu khung giờ, thời gian nghỉ, dung sai và thiết lập tăng ca của ca làm.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param request dữ liệu để lưu ca làm việc
     */
    void saveShift(String actor, SaveAttendanceShiftRequest request);

    /**
     * Lưu ký hiệu theo buổi cùng số công quy đổi và tỷ lệ hưởng lương.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param request dữ liệu để lưu ký hiệu chấm công theo buổi
     */
    void saveSymbol(String actor, SaveAttendanceSymbolRequest request);

    /**
     * Lưu đơn giá lương theo giờ của nhân viên từ tháng hiệu lực.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param request dữ liệu để lưu đơn giá lương theo giờ
     */
    void saveRate(String actor, SaveAttendanceRateRequest request);

    /**
     * Tạo kỳ công nếu chi nhánh chưa có kỳ công cho tháng yêu cầu.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param request dữ liệu để tạo kỳ chấm công
     * @return kỳ chấm công sau khi xử lý
     */
    AttendancePeriodResponse createPeriod(String actor, CreateAttendancePeriodRequest request);

    /**
     * Lưu dòng công thủ công trong kỳ còn mở và kiểm tra ca bị trùng.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param periodId định danh kỳ chấm công
     * @param request dữ liệu để lưu dòng chấm công của nhân viên theo ngày và ca
     * @throws com.hoandev.pinedrink.exception.BaseException nếu kỳ đã chốt, dữ liệu công không hợp lệ hoặc
     *   trùng ca
     */
    void saveEntry(String actor, String periodId, SaveAttendanceEntryRequest request);

    /**
     * Lấy tài nguyên Excel mẫu đã đóng gói theo chế độ chấm công.
     *
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @return tệp Excel mẫu ứng với chế độ đã chọn
     */
    Resource importTemplate(AttendanceMode mode);

    /**
     * Đọc và đối chiếu bảng công Excel. Khi xác nhận, chỉ ghi dữ liệu nếu toàn bộ tệp hợp lệ.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param periodId định danh kỳ chấm công
     * @param file tệp Excel chấm công cần kiểm tra
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @param confirm {@code true} để ghi dữ liệu hợp lệ, {@code false} để xem trước
     * @return kết quả theo từng dòng cùng số lượng nhập, bỏ qua hoặc lỗi
     * @throws com.hoandev.pinedrink.exception.BaseException nếu tệp không đúng mẫu, kỳ đã chốt hoặc tài khoản
     *   thiếu quyền nhập
     */
    AttendanceImportResponse importFile(String actor, String periodId, MultipartFile file, AttendanceMode mode, boolean confirm);

    /**
     * Chốt kỳ công để ngăn nhập hoặc sửa dữ liệu công trước khi tính lương.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param periodId định danh kỳ chấm công
     * @throws com.hoandev.pinedrink.exception.BaseException nếu kỳ chưa có dòng công hoặc tài khoản thiếu
     *   quyền chốt kỳ
     */
    void closePeriod(String actor, String periodId);

    /**
     * Sinh bảng lương nháp từ kỳ đã chốt bằng đơn giá có hiệu lực theo tháng. Nếu đã có bảng lương, trả bảng
     * hiện có để giữ phụ cấp và kết quả đã lưu.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param periodId định danh kỳ chấm công
     * @return bảng lương của kỳ cùng các dòng lương tính theo nhân viên
     * @throws com.hoandev.pinedrink.exception.BaseException nếu kỳ chưa chốt, thiếu đơn giá có hiệu lực hoặc
     *   tài khoản thiếu quyền tính lương
     */
    PayrollResponse generate(String actor, String periodId);

    /**
     * Cập nhật phụ cấp trên dòng lương khi bảng lương còn nháp.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param payrollId định danh bảng lương
     * @param lineId định danh dòng lương
     * @param amount mức phụ cấp tính bằng đồng
     * @throws com.hoandev.pinedrink.exception.BaseException nếu bảng đã xác nhận, dòng lương không thuộc bảng
     *   hoặc tài khoản thiếu quyền
     */
    void setAllowance(String actor, String payrollId, String lineId, BigDecimal amount);

    /**
     * Xác nhận bảng lương nháp của chi nhánh.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param payrollId định danh bảng lương
     */
    void confirmPayroll(String actor, String payrollId);

    List<PayrollPaymentResponse> payrollPayments(String actor, String payrollId);

    void recordPayrollPayment(String actor, String payrollId, RecordPayrollPaymentRequest request);
}
