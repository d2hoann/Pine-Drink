package com.hoandev.pinedrink.service.impl;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import com.hoandev.pinedrink.entity.enums.PayrollPaymentStatus;
import com.hoandev.pinedrink.entity.enums.PeriodListType;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.request.Attendance.PeriodListRequest;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodOverviewResponse.PayrollTotals;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodOverviewResponse.AttendanceTotals;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodOverviewResponse;
import java.util.function.Predicate;
import com.hoandev.pinedrink.entity.Account;
import com.hoandev.pinedrink.entity.AttendanceEmployee;
import com.hoandev.pinedrink.entity.AttendanceEmployeeRate;
import com.hoandev.pinedrink.entity.AttendanceEntry;
import com.hoandev.pinedrink.entity.AttendancePeriod;
import com.hoandev.pinedrink.entity.AttendanceShift;
import com.hoandev.pinedrink.entity.AttendanceSymbol;
import com.hoandev.pinedrink.entity.Payroll;
import com.hoandev.pinedrink.entity.PayrollLine;
import com.hoandev.pinedrink.entity.PayrollPayment;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceEmployeeRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceShiftRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceSymbolRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceRateRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.CreateAttendancePeriodRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.RecordPayrollPaymentRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceEntryRequest;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceBranchResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceAccountResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceEmployeeResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceShiftResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceRateResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceSetupResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendancePeriodResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceSummaryResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceSymbolResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceMonthResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollPaymentResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceImportRowResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceImportResponse;
import com.hoandev.pinedrink.entity.enums.AttendanceEntrySource;
import com.hoandev.pinedrink.entity.enums.AttendanceImportStatus;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import com.hoandev.pinedrink.entity.enums.AttendancePeriodStatus;
import com.hoandev.pinedrink.entity.enums.PayrollStatus;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.AttendancePayrollMapper;
import com.hoandev.pinedrink.repository.AccountRepository;
import com.hoandev.pinedrink.repository.AttendanceEmployeeRepository;
import com.hoandev.pinedrink.repository.AttendanceEmployeeRateRepository;
import com.hoandev.pinedrink.repository.AttendanceEntryRepository;
import com.hoandev.pinedrink.repository.AttendancePeriodRepository;
import com.hoandev.pinedrink.repository.AttendanceShiftRepository;
import com.hoandev.pinedrink.repository.AttendanceSymbolRepository;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.PayrollRepository;
import com.hoandev.pinedrink.repository.PayrollLineRepository;
import com.hoandev.pinedrink.repository.PayrollPaymentRepository;
import com.hoandev.pinedrink.repository.result.AttendanceSummaryResult;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.AttendancePayrollService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.hoandev.pinedrink.utils.Constants.ATTENDANCE_MANAGE;
import static com.hoandev.pinedrink.utils.Constants.ATTENDANCE_VIEW;
import static com.hoandev.pinedrink.utils.Constants.PAYROLL_MANAGE;
import static com.hoandev.pinedrink.utils.Constants.PAYROLL_VIEW;

/** Lưu công và sinh lương trong giao dịch, dùng khóa kỳ công để tuần tự hóa thao tác ghi. */
@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class AttendancePayrollServiceImpl implements AttendancePayrollService {

    private static final List<String> PERMISSIONS = List.of(ATTENDANCE_VIEW, ATTENDANCE_MANAGE, PAYROLL_VIEW, PAYROLL_MANAGE);

    private final AccessScopeService accessScopeService;
    private final BranchRepository branchRepository;
    private final AccountRepository accountRepository;
    private final AttendanceEmployeeRepository employeeRepository;
    private final AttendanceShiftRepository shiftRepository;
    private final AttendanceSymbolRepository symbolRepository;
    private final AttendanceEmployeeRateRepository rateRepository;
    private final AttendancePeriodRepository periodRepository;
    private final AttendanceEntryRepository entryRepository;
    private final PayrollRepository payrollRepository;
    private final PayrollLineRepository payrollLineRepository;
    private final PayrollPaymentRepository payrollPaymentRepository;
    private final AttendancePayrollMapper mapper;
    private final AttendanceWorkbook workbook;

    /**
     * Khởi tạo thành phần xử lý chấm công và tính lương với các phụ thuộc cần dùng.
     *
     * @param accessScopeService dịch vụ phạm vi truy cập được sử dụng
     * @param branchRepository repository truy cập chi nhánh
     * @param accountRepository repository truy cập tài khoản
     * @param employeeRepository repository truy cập nhân viên chấm công
     * @param shiftRepository repository truy cập ca làm việc
     * @param symbolRepository repository truy cập ký hiệu chấm công theo buổi
     * @param rateRepository repository truy cập đơn giá giờ theo tháng hiệu lực
     * @param periodRepository repository truy cập kỳ chấm công
     * @param entryRepository repository truy cập dòng chấm công của nhân viên theo ngày và ca
     * @param payrollRepository repository truy cập bảng lương
     * @param payrollLineRepository repository truy cập dòng lương của nhân viên
     * @param payrollPaymentRepository repository lưu lịch sử chi lương
     * @param mapper bộ ánh xạ dữ liệu chấm công và tính lương
     * @param workbook tệp bảng tính Excel đã mở
     */
    public AttendancePayrollServiceImpl(
            AccessScopeService accessScopeService,
            BranchRepository branchRepository,
            AccountRepository accountRepository,
            AttendanceEmployeeRepository employeeRepository,
            AttendanceShiftRepository shiftRepository,
            AttendanceSymbolRepository symbolRepository,
            AttendanceEmployeeRateRepository rateRepository,
            AttendancePeriodRepository periodRepository,
            AttendanceEntryRepository entryRepository,
            PayrollRepository payrollRepository,
            PayrollLineRepository payrollLineRepository,
            PayrollPaymentRepository payrollPaymentRepository,
            AttendancePayrollMapper mapper,
            AttendanceWorkbook workbook) {
        this.accessScopeService = accessScopeService;
        this.branchRepository = branchRepository;
        this.accountRepository = accountRepository;
        this.employeeRepository = employeeRepository;
        this.shiftRepository = shiftRepository;
        this.symbolRepository = symbolRepository;
        this.rateRepository = rateRepository;
        this.periodRepository = periodRepository;
        this.entryRepository = entryRepository;
        this.payrollRepository = payrollRepository;
        this.payrollLineRepository = payrollLineRepository;
        this.payrollPaymentRepository = payrollPaymentRepository;
        this.mapper = mapper;
        this.workbook = workbook;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public List<AttendanceBranchResponse> branches(String actor) {
        Map<String, List<String>> permissions = accessScopeService.resolveBranchPermissions(actor, null, PERMISSIONS);
        if (permissions.isEmpty()) {
            return List.of();
        }
        return branchRepository.findByIdInOrderByNameAscIdAsc(permissions.keySet()).stream()
                .map(branch -> mapper.toBranchResponse(branch, permissions.get(branch.getId())))
                .toList();
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public AttendanceSetupResponse setup(String actor, String branchId) {
        List<String> permissions = branchPermissions(actor, branchId);
        List<AttendanceEmployeeResponse> employees = employeeRepository.findByBranchOrderByName(branchId).stream()
                .map(mapper::toEmployeeResponse).toList();
        List<AttendanceShiftResponse> shifts = canViewAttendance(permissions)
                ? shiftRepository.findByBranchIdOrderByStartTimeAscCodeAsc(branchId).stream()
                        .map(mapper::toShiftResponse).toList()
                : List.of();
        List<AttendanceAccountResponse> accounts = permissions.contains(ATTENDANCE_MANAGE)
                ? accountRepository.findActiveStaffByBranch(branchId, null, LocalDateTime.now()).stream()
                        .map(mapper::toAccountResponse).toList()
                : List.of();
        List<AttendanceRateResponse> rates = canViewPayroll(permissions)
                ? rateRepository.findByEmployeeBranchIdOrderByEffectiveMonthDescEmployeeIdAsc(branchId).stream()
                        .map(mapper::toRateResponse).toList()
                : List.of();
        List<AttendanceSymbolResponse> symbols = canViewAttendance(permissions)
                ? symbolRepository.findByBranchIdOrderByCode(branchId).stream().map(mapper::toSymbolResponse).toList()
                : List.of();
        return new AttendanceSetupResponse(employees, shifts, accounts, rates, symbols);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendancePeriodOverviewResponse> periods(String actor, PeriodListRequest request) {
        String branchId = isBlank(request.branchId()) ? null : request.branchId();
        Map<String, List<String>> permissions = accessScopeService.resolveBranchPermissions(actor, branchId, PERMISSIONS);
        List<String> branchIds = permissions.entrySet().stream()
                .filter(entry -> request.type() == PeriodListType.ATTENDANCE
                        ? canViewAttendance(entry.getValue()) : canViewPayroll(entry.getValue()))
                .map(Map.Entry::getKey).toList();
        if (branchId != null && branchIds.isEmpty()) {
            throw new AccessDeniedException("Không có quyền tại chi nhánh.");
        }
        LocalDate from = isBlank(request.from()) ? LocalDate.of(1900, 1, 1) : parseMonth(request.from());
        LocalDate to = isBlank(request.to()) ? LocalDate.of(9999, 12, 1) : parseMonth(request.to());
        if (from.isAfter(to)) {
            throw invalid("Tháng bắt đầu phải trước hoặc cùng tháng kết thúc.");
        }
        Page<AttendancePeriod> periods = findPeriods(request, branchIds, from, to);
        // Chỉ đọc số liệu của phần công hoặc phần lương mà người xem có quyền tại chi nhánh.
        Map<String, AttendanceTotals> attendance = attendanceTotals(periodIds(periods.getContent(),
                period -> canViewAttendance(permissions.get(period.getBranch().getId()))));
        Map<String, PayrollTotals> payrolls = payrollTotals(periodIds(periods.getContent(),
                period -> canViewPayroll(permissions.get(period.getBranch().getId()))));
        return PageResponse.from(periods.map(period -> {
            boolean attendanceVisible = canViewAttendance(permissions.get(period.getBranch().getId()));
            return mapper.toPeriodOverview(period,
                    attendanceVisible ? attendance.getOrDefault(period.getId(), AttendanceTotals.EMPTY) : null,
                    payrolls.get(period.getId()));
        }));
    }

    /**
     * Đọc một trang danh sách kỳ công ứng với loại danh sách.
     *
     * @param request loại danh sách, trạng thái và trang cần đọc
     * @param branchIds các chi nhánh được phép xem
     * @param from tháng đầu
     * @param to tháng cuối
     * @return trang danh sách kỳ công
     */
    private Page<AttendancePeriod> findPeriods(PeriodListRequest request, List<String> branchIds, LocalDate from, LocalDate to) {
        Pageable pageable = PageRequest.of(request.page(), request.size());
        if (branchIds.isEmpty()) {
            return Page.empty(pageable);
        }
        return switch (request.type()) {
            case ATTENDANCE -> periodRepository.findAttendancePage(branchIds, from, to,
                    parseStatus(AttendancePeriodStatus.class, request.status()), pageable);
            case PAYROLL -> periodRepository.findPayrollPage(branchIds, from, to,
                    parseStatus(PayrollStatus.class, request.status()), pageable);
            case PAYMENT -> {
                PayrollPaymentStatus status = parseStatus(PayrollPaymentStatus.class, request.status());
                yield periodRepository.findPaymentPage(branchIds, from, to, status == null ? null : status.name(), pageable);
            }
            case PAYROLL_PENDING -> periodRepository.findPendingPayrollPage(branchIds, from, to, pageable);
        };
    }

    private static <T extends Enum<T>> T parseStatus(Class<T> type, String status) {
        if (isBlank(status)) {
            return null;
        }
        try {
            return Enum.valueOf(type, status);
        } catch (IllegalArgumentException ex) {
            throw invalid("Trạng thái cần lọc không hợp lệ.");
        }
    }

    private static List<String> periodIds(List<AttendancePeriod> periods, Predicate<AttendancePeriod> visible) {
        return periods.stream().filter(visible).map(AttendancePeriod::getId).toList();
    }

    /**
     * Đọc số liệu công cộng dồn của các kỳ.
     *
     * @param periodIds định danh các kỳ công
     * @return số liệu công theo định danh kỳ
     */
    private Map<String, AttendanceTotals> attendanceTotals(List<String> periodIds) {
        if (periodIds.isEmpty()) {
            return Map.of();
        }
        return entryRepository.sumByPeriodIds(periodIds).stream().collect(Collectors.toMap(
                AttendanceEntryRepository.PeriodTotals::getPeriodId,
                row -> new AttendanceTotals(row.getEmployees(), row.getShifts(), row.getAbsentShifts(),
                        row.getWorkMinutes(), row.getPaidMinutes(), row.getOvertimeMinutes())));
    }

    /**
     * Đọc bảng lương của các kỳ cùng số tiền phải trả và đã trả.
     *
     * @param periodIds định danh các kỳ công
     * @return bảng lương theo định danh kỳ
     */
    private Map<String, PayrollTotals> payrollTotals(List<String> periodIds) {
        List<Payroll> payrolls = periodIds.isEmpty() ? List.of() : payrollRepository.findByPeriodIds(periodIds);
        if (payrolls.isEmpty()) {
            return Map.of();
        }
        List<String> payrollIds = payrolls.stream().map(Payroll::getId).toList();
        Map<String, PayrollLineRepository.PayrollTotal> totals = payrollLineRepository.sumByPayrollIds(payrollIds).stream()
                .collect(Collectors.toMap(PayrollLineRepository.PayrollTotal::getPayrollId, Function.identity()));
        Map<String, BigDecimal> paid = payrollPaymentRepository.sumByPayrollIds(payrollIds).stream().collect(Collectors.toMap(
                PayrollPaymentRepository.PayrollPaid::getPayrollId, PayrollPaymentRepository.PayrollPaid::getAmount));
        return payrolls.stream().collect(Collectors.toMap(payroll -> payroll.getPeriod().getId(), payroll -> {
            PayrollLineRepository.PayrollTotal total = totals.get(payroll.getId());
            return mapper.toPayrollTotals(payroll, total == null ? 0 : total.getEmployees(),
                    total == null ? BigDecimal.ZERO : total.getTotal(), paid.getOrDefault(payroll.getId(), BigDecimal.ZERO));
        }));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public AttendanceMonthResponse month(String actor, String branchId, String month) {
        List<String> permissions = branchPermissions(actor, branchId);
        AttendancePeriod period = periodRepository.findByBranchAndMonth(branchId, parseMonth(month)).orElse(null);
        if (period == null) {
            return new AttendanceMonthResponse(null, List.of(), List.of(), null);
        }
        boolean attendance = canViewAttendance(permissions);
        return new AttendanceMonthResponse(mapper.toPeriodResponse(period),
                attendance ? entryRepository.findByPeriodWithDetails(period.getId()).stream()
                        .map(mapper::toEntryResponse).toList() : List.of(),
                attendance ? summarize(period.getId()) : List.of(),
                canViewPayroll(permissions) ? payrollRepository.findByPeriodWithDetails(period.getId())
                        .map(this::toPayrollResponse).orElse(null) : null);
    }

    /** {@inheritDoc} */
    @Override
    public void saveEmployee(String actor, SaveAttendanceEmployeeRequest request) {
        String branchId = request.getBranchId();
        require(actor, branchId, ATTENDANCE_MANAGE);
        Account account = accountRepository.findActiveStaffByBranch(branchId, request.getAccountId(), LocalDateTime.now())
                .stream().findFirst()
                .orElseThrow(() -> invalid("Tài khoản cần đang hoạt động và có vai trò nhân viên tại chi nhánh đã chọn."));
        AttendanceEmployee employee = employeeRepository.findByBranchIdAndAccountId(branchId, account.getId())
                .orElseGet(() -> {
                    AttendanceEmployee newEmployee = new AttendanceEmployee();
                    newEmployee.setBranch(branchRepository.getReferenceById(branchId));
                    newEmployee.setAccount(account);
                    return newEmployee;
                });
        employee.setExternalCode(validatedCode(request.getExternalCode()));
        try {
            employeeRepository.saveAndFlush(employee);
        } catch (DataIntegrityViolationException ex) {
            throw conflict("Mã chấm công đã được sử dụng tại chi nhánh hoặc hồ sơ vừa được cập nhật. Hãy tải lại.");
        }
    }

    /** {@inheritDoc} */
    @Override
    public void saveShift(String actor, SaveAttendanceShiftRequest request) {
        String branchId = request.getBranchId();
        require(actor, branchId, ATTENDANCE_MANAGE);
        int duration = AttendanceRules.durationMinutes(request.getStartTime(), request.getEndTime());
        if (request.getStandardBreakMinutes() >= duration) {
            throw invalid("Nghỉ mặc định phải ngắn hơn thời lượng ca.");
        }
        String code = validatedCode(request.getCode());
        String externalCode = validatedCode(request.getExternalCode());
        AttendanceShift shift;
        if (request.getId() == null) {
            shift = new AttendanceShift();
            shift.setBranch(branchRepository.getReferenceById(branchId));
        } else {
            shift = shiftRepository.findByIdAndBranchId(request.getId(), branchId)
                    .orElseThrow(() -> missing("Không tìm thấy ca làm ở chi nhánh đã chọn."));
        }
        mapper.updateShift(shift, request, code, externalCode);
        try {
            shiftRepository.saveAndFlush(shift);
        } catch (DataIntegrityViolationException ex) {
            throw conflict("Mã ca hoặc mã ca bên chấm công đã tồn tại tại chi nhánh.");
        }
    }

    /** {@inheritDoc} */
    @Override
    public void saveSymbol(String actor, SaveAttendanceSymbolRequest request) {
        String branchId = request.getBranchId();
        require(actor, branchId, ATTENDANCE_MANAGE);
        String code = AttendanceWorkbook.normalizeCode(request.getCode());
        if (code.isBlank() || code.length() > 20) {
            throw invalid("Ký hiệu chấm công phải có từ 1 đến 20 ký tự.");
        }
        BigDecimal units = request.getSessionUnits();
        if (units.compareTo(BigDecimal.ONE) != 0 && units.compareTo(new BigDecimal("0.5")) != 0) {
            throw invalid("Số công của ký hiệu phải là 0,5 hoặc 1.");
        }
        AttendanceSymbol symbol = symbolRepository.findByBranchIdAndCode(branchId, code).orElseGet(() -> {
            AttendanceSymbol newSymbol = new AttendanceSymbol();
            newSymbol.setBranch(branchRepository.getReferenceById(branchId));
            newSymbol.setCode(code);
            return newSymbol;
        });
        symbol.setName(request.getName().trim());
        symbol.setSessionUnits(units);
        symbol.setPaidPercent((short) request.getPaidPercent());
        symbol.setWorked(request.isWorked());
        symbol.setActive(request.isActive());
        try {
            symbolRepository.saveAndFlush(symbol);
        } catch (DataIntegrityViolationException ex) {
            throw conflict("Ký hiệu vừa được thêm. Hãy tải lại danh mục.");
        }
    }

    /** {@inheritDoc} */
    @Override
    public void saveRate(String actor, SaveAttendanceRateRequest request) {
        require(actor, request.getBranchId(), PAYROLL_MANAGE);
        if (employeeRepository.findByIdAndBranchId(request.getEmployeeId(), request.getBranchId()).isEmpty()) {
            throw missing("Không tìm thấy nhân viên ở chi nhánh đã chọn.");
        }
        rateRepository.upsert(request.getEmployeeId(), parseMonth(request.getMonth()), request.getHourlyRate());
    }

    /** {@inheritDoc} */
    @Override
    public AttendancePeriodResponse createPeriod(String actor, CreateAttendancePeriodRequest request) {
        String branchId = request.getBranchId();
        require(actor, branchId, ATTENDANCE_MANAGE);
        LocalDate month = parseMonth(request.getMonth());
        periodRepository.insertIfAbsent(UUID.randomUUID().toString(), branchId, month);
        return periodRepository.findByBranchAndMonth(branchId, month).map(mapper::toPeriodResponse).orElseThrow();
    }

    /** {@inheritDoc} */
    @Override
    public void saveEntry(String actor, String periodId, SaveAttendanceEntryRequest request) {
        authorizePeriod(actor, periodId, ATTENDANCE_MANAGE);
        // Dùng chung khóa kỳ công với luồng chốt kỳ để tránh ghi ca khi kỳ vừa đóng.
        AttendancePeriod period = lockPeriod(periodId);
        requireOpen(period);
        String branchId = period.getBranch().getId();
        AttendanceEmployee employee = employeeRepository.findByIdAndBranchId(request.getEmployeeId(), branchId)
                .orElseThrow(() -> invalid("Nhân viên và ca làm phải thuộc chi nhánh của kỳ công."));
        AttendanceShift shift = shiftRepository.findByIdAndBranchId(request.getShiftId(), branchId)
                .orElseThrow(() -> invalid("Nhân viên và ca làm phải thuộc chi nhánh của kỳ công."));
        AttendanceEntry entry;
        if (request.getId() == null) {
            entry = newEntry(period, employee, shift, AttendanceEntrySource.MANUAL, actor);
        } else {
            entry = entryRepository.findByIdAndPeriodId(request.getId(), periodId)
                    .orElseThrow(() -> missing("Không tìm thấy ca đã ghi trong kỳ công."));
            if (entry.getMode() != request.getMode()) {
                throw invalid("Không thể đổi hình thức chấm công của ca đã ghi.");
            }
        }
        List<AttendanceEntry> sameDay = entryRepository
                .findByPeriodIdAndEmployeeIdAndWorkDate(periodId, employee.getId(), request.getWorkDate()).stream()
                .filter(row -> !row.getId().equals(request.getId()))
                .toList();
        if (sameDay.stream().anyMatch(row -> row.getShift().getId().equals(request.getShiftId()))) {
            throw conflict("Nhân viên đã có bản ghi cho ca này trong ngày.");
        }
        AttendanceSymbol symbol = null;
        if (request.getMode() == AttendanceMode.SESSION) {
            String code = normalizeSymbol(request.getSymbolCode());
            symbol = symbolRepository.findByBranchIdAndCode(branchId, code).orElse(null);
            requireSymbol(symbol, entry.getSymbolCode());
        }
        entry.setEmployee(employee);
        entry.setShift(shift);
        AttendanceRules.apply(entry, request, symbol);
        if (overlaps(entry, sameDay)) {
            throw conflict("Giờ vào/ra bị trùng với ca đã có của nhân viên.");
        }
        if (request.getId() != null) {
            if (request.getReason() == null || request.getReason().isBlank()) {
                throw invalid("Nhập lý do sửa ca.");
            }
            entry.setCorrectionReason(request.getReason().trim());
            entry.setUpdatedBy(actor);
            entry.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC).withNano(0));
        }
        entryRepository.save(entry);
    }

    /** {@inheritDoc} */
    @Override
    public Resource importTemplate(AttendanceMode mode) {
        String filename = switch (mode) {
            case HOUR -> "cham-cong-theo-gio.xlsx";
            case SESSION -> "cham-cong-theo-buoi.xlsx";
        };
        return new ClassPathResource("templates/attendance/" + filename);
    }

    /** {@inheritDoc} */
    @Override
    public AttendanceImportResponse importFile(
            String actor, String periodId, MultipartFile file, AttendanceMode mode, boolean confirm) {
        authorizePeriod(actor, periodId, ATTENDANCE_MANAGE);
        List<AttendanceWorkbook.SourceRow> imported = workbook.read(file, mode);
        // Khi xác nhận, kiểm lại tệp trên dữ liệu mới nhất dưới khóa kỳ công.
        AttendancePeriod period = confirm ? lockPeriod(periodId) : periodRepository.findById(periodId)
                .orElseThrow(() -> missing("Không tìm thấy kỳ công."));
        requireOpen(period);
        String branchId = period.getBranch().getId();
        Map<String, AttendanceEmployee> employees = byCode(employeeRepository.findByBranchOrderByName(branchId),
                AttendanceEmployee::getExternalCode);
        Map<String, AttendanceShift> shifts = byCode(shiftRepository.findByBranchIdOrderByStartTimeAscCodeAsc(branchId),
                AttendanceShift::getExternalCode);
        Map<String, AttendanceSymbol> symbols = mode == AttendanceMode.SESSION
                ? byCode(symbolRepository.findByBranchIdOrderByCode(branchId), AttendanceSymbol::getCode)
                : Map.of();
        Map<PersonDay, List<AttendanceEntry>> byDay = new HashMap<>();
        for (AttendanceEntry entry : entryRepository.findByPeriodWithDetails(periodId)) {
            PersonDay day = new PersonDay(entry.getEmployee().getId(), entry.getWorkDate());
            byDay.computeIfAbsent(day, ignored -> new ArrayList<>()).add(entry);
        }
        String branchCode = AttendanceWorkbook.normalizeCode(period.getBranch().getCode());
        List<AttendanceImportRowResponse> results = new ArrayList<>();
        List<AttendanceEntry> newRows = new ArrayList<>();
        AttendanceImportContext context = new AttendanceImportContext(period, actor, branchCode, mode,
                employees, shifts, symbols, byDay);
        for (AttendanceWorkbook.SourceRow row : imported) {
            results.add(reviewRow(row, context, newRows));
        }
        long errors = results.stream().filter(row -> row.getStatus() == AttendanceImportStatus.ERROR).count();
        long duplicates = results.size() - errors - newRows.size();
        // Chỉ ghi cả đợt khi không còn dòng lỗi, bỏ qua các ca trùng khớp.
        boolean saved = confirm && errors == 0;
        if (saved) {
            entryRepository.saveAll(newRows);
        }
        return new AttendanceImportResponse(results, newRows.size(), duplicates, errors, saved);
    }

    /** {@inheritDoc} */
    @Override
    public void closePeriod(String actor, String periodId) {
        authorizePeriod(actor, periodId, ATTENDANCE_MANAGE);
        AttendancePeriod period = lockPeriod(periodId);
        if (period.getStatus() == AttendancePeriodStatus.CLOSED) {
            return;
        }
        if (!entryRepository.existsByPeriodId(periodId)) {
            throw conflict("Kỳ công đang trống. Cần ghi nhận ít nhất một ca trước khi chốt.");
        }
        period.setStatus(AttendancePeriodStatus.CLOSED);
        period.setClosedBy(actor);
        period.setClosedAt(LocalDateTime.now(ZoneOffset.UTC).withNano(0));
    }

    /** {@inheritDoc} */
    @Override
    public PayrollResponse generate(String actor, String periodId) {
        authorizePeriod(actor, periodId, PAYROLL_MANAGE);
        AttendancePeriod period = lockPeriod(periodId);
        if (period.getStatus() != AttendancePeriodStatus.CLOSED) {
            throw conflict("Cần chốt kỳ công trước khi sinh bảng lương.");
        }
        // Trả lại bảng lương đã sinh để giữ phụ cấp và số liệu đã lưu.
        Optional<Payroll> existing = payrollRepository.findByPeriodWithDetails(periodId);
        if (existing.isPresent()) {
            return toPayrollResponse(existing.get());
        }
        // Đơn giá xếp từ mới đến cũ, lấy giá đầu tiên có hiệu lực trong kỳ.
        Map<String, BigDecimal> applicableRates = new HashMap<>();
        for (AttendanceEmployeeRate rate : rateRepository
                .findByEmployeeBranchIdOrderByEffectiveMonthDescEmployeeIdAsc(period.getBranch().getId())) {
            if (!rate.getEffectiveMonth().isAfter(period.getPeriodMonth())) {
                applicableRates.putIfAbsent(rate.getEmployee().getId(), rate.getHourlyRate());
            }
        }
        List<AttendanceSummaryResult> rows = entryRepository.summarizeByPeriod(periodId);
        List<String> missingRates = rows.stream().filter(row -> !applicableRates.containsKey(row.getEmployeeId()))
                .map(AttendanceSummaryResult::getEmployeeName).toList();
        if (!missingRates.isEmpty()) {
            throw conflict("Thiếu đơn giá trong kỳ cho: " + String.join(", ", missingRates));
        }
        Payroll payroll = new Payroll();
        payroll.setPeriod(period);
        payroll.setCreatedBy(actor);
        payrollRepository.save(payroll);
        List<PayrollLine> lines = new ArrayList<>();
        for (AttendanceSummaryResult row : rows) {
            BigDecimal rate = applicableRates.get(row.getEmployeeId());
            AttendanceEmployee employee = employeeRepository.getReferenceById(row.getEmployeeId());
            // Tách phút làm thêm khỏi công thường. Mẫu số 6000 đổi phút sang giờ và tỷ lệ từ phần trăm.
            BigDecimal base = rate.multiply(BigDecimal.valueOf(row.getPaidMinutes() - row.getOvertimeMinutes()))
                    .divide(BigDecimal.valueOf(60), 0, RoundingMode.HALF_UP);
            BigDecimal overtime = rate.multiply(BigDecimal.valueOf(row.getWeightedOvertimeMinutes()))
                    .divide(BigDecimal.valueOf(6000), 0, RoundingMode.HALF_UP);
            lines.add(mapper.toPayrollLine(payroll, employee, row, rate, base, overtime));
        }
        payrollLineRepository.saveAll(lines);
        return toPayrollResponse(payroll);
    }

    /** {@inheritDoc} */
    @Override
    public void setAllowance(String actor, String payrollId, String lineId, BigDecimal amount) {
        Payroll payroll = lockAuthorizedPayroll(actor, payrollId);
        if (payroll.getStatus() != PayrollStatus.DRAFT) {
            throw conflict("Bảng lương đã xác nhận.");
        }
        PayrollLine line = payrollLineRepository.findByIdAndPayrollId(lineId, payrollId)
                .orElseThrow(() -> missing("Không tìm thấy dòng lương trong bảng."));
        line.setAllowance(amount);
    }

    /** {@inheritDoc} */
    @Override
    public void confirmPayroll(String actor, String payrollId) {
        Payroll payroll = lockAuthorizedPayroll(actor, payrollId);
        if (payroll.getStatus() == PayrollStatus.DRAFT) {
            payroll.setStatus(PayrollStatus.CONFIRMED);
            payroll.setConfirmedAt(LocalDateTime.now(ZoneOffset.UTC).withNano(0));
            payroll.setConfirmedBy(actor);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayrollPaymentResponse> payrollPayments(String actor, String payrollId) {
        if (!canViewPayroll(branchPermissions(actor, payrollBranchId(payrollId)))) {
            throw new AccessDeniedException("Không có quyền xem lương tại chi nhánh.");
        }
        return payrollPaymentRepository.findHistory(payrollId);
    }

    @Override
    public void recordPayrollPayment(String actor, String payrollId, RecordPayrollPaymentRequest request) {
        Payroll payroll = lockAuthorizedPayroll(actor, payrollId);
        if (payroll.getStatus() != PayrollStatus.CONFIRMED) {
            throw conflict("Cần xác nhận bảng lương trước khi ghi nhận thanh toán.");
        }

        Map<String, BigDecimal> amounts = new HashMap<>();
        for (var line : request.lines()) {
            String lineId = line.lineId().toLowerCase(Locale.ROOT);
            if (amounts.putIfAbsent(lineId, line.amount()) != null) {
                throw invalid("Mỗi nhân viên chỉ được xuất hiện một lần trong đợt chi.");
            }
        }
        String batchId = request.batchId().toString();
        String note = request.note() == null || request.note().isBlank() ? null : request.note().strip();
        var recorded = payrollPaymentRepository.findByPayrollLinePayrollIdAndBatchId(payrollId, batchId);
        if (!recorded.isEmpty()) {
            boolean samePayment = recorded.size() == amounts.size() && recorded.stream().allMatch(payment -> {
                BigDecimal amount = amounts.get(payment.getPayrollLine().getId());
                return amount != null && amount.compareTo(payment.getAmount()) == 0
                        && request.paidOn().equals(payment.getPaidOn()) && request.method() == payment.getMethod()
                        && Objects.equals(note, payment.getNote());
            });
            if (!samePayment) throw conflict("Mã đợt chi này đã được dùng cho nội dung khác.");
            return;
        }

        ZoneId branchZone = ZoneId.of(payroll.getPeriod().getBranch().getTimezone());
        if (request.paidOn().getYear() < 1000 || request.paidOn().isAfter(LocalDate.now(branchZone))) {
            throw invalid("Ngày thanh toán không hợp lệ.");
        }
        var lines = payrollLineRepository.findByPayrollIdAndIdIn(payrollId, amounts.keySet());
        if (lines.size() != amounts.size()) {
            throw missing("Có dòng lương không thuộc bảng lương này.");
        }
        var paidAmounts = payrollPaymentRepository.sumByLineIds(amounts.keySet()).stream()
                .collect(Collectors.toMap(PayrollPaymentRepository.PaidAmount::getLineId,
                        PayrollPaymentRepository.PaidAmount::getAmount));

        var recordedAt = LocalDateTime.now(ZoneOffset.UTC).withNano(0);
        var recordedBy = accountRepository.getReferenceById(actor);
        List<PayrollPayment> payments = new ArrayList<>();
        for (PayrollLine line : lines) {
            BigDecimal amount = amounts.get(line.getId());
            BigDecimal outstanding = line.total().subtract(paidAmounts.getOrDefault(line.getId(), BigDecimal.ZERO));
            if (amount.compareTo(outstanding) > 0) {
                throw conflict("Tiền chi vượt số còn phải trả của " + line.getEmployeeName() + ".");
            }
            PayrollPayment payment = new PayrollPayment();
            payment.setPayrollLine(line);
            payment.setBatchId(batchId);
            payment.setAmount(amount);
            payment.setPaidOn(request.paidOn());
            payment.setMethod(request.method());
            payment.setNote(note);
            payment.setRecordedAt(recordedAt);
            payment.setRecordedBy(recordedBy);
            payments.add(payment);
        }
        payrollPaymentRepository.saveAll(payments);
    }

    /**
     * Tổng hợp số ca, phút làm, công theo buổi và tăng ca theo từng nhân viên trong kỳ.
     *
     * @param periodId định danh kỳ chấm công
     * @return danh sách chấm công thỏa các điều kiện yêu cầu
     */
    private List<AttendanceSummaryResponse> summarize(String periodId) {
        return entryRepository.summarizeByPeriod(periodId).stream().map(mapper::toSummaryResponse).toList();
    }

    /**
     * Chuyển dữ liệu bảng lương sang kiểu phản hồi của API.
     *
     * @param payroll bảng lương
     * @return bảng lương sau khi xử lý
     */
    private PayrollResponse toPayrollResponse(Payroll payroll) {
        return mapper.toPayrollResponse(payroll,
                payrollLineRepository.findByPayrollIdOrderByEmployeeNameAscIdAsc(payroll.getId()));
    }

    /**
     * Kiểm tra quyền thao tác tại chi nhánh sở hữu kỳ công.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param periodId định danh kỳ chấm công
     * @param permission mã quyền cần kiểm tra
     */
    private void authorizePeriod(String actor, String periodId, String permission) {
        String branchId = periodRepository.findBranchIdById(periodId)
                .orElseThrow(() -> missing("Không tìm thấy kỳ công."));
        require(actor, branchId, permission);
    }

    /**
     * Đọc và khóa kỳ công trong giao dịch trước khi sửa.
     *
     * @param periodId định danh kỳ chấm công
     * @return kỳ chấm công sau khi xử lý
     */
    private AttendancePeriod lockPeriod(String periodId) {
        return periodRepository.findByIdForUpdate(periodId)
                .orElseThrow(() -> missing("Không tìm thấy kỳ công."));
    }

    /**
     * Kiểm tra quyền lương của chi nhánh rồi khóa bảng lương để cập nhật.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param payrollId định danh bảng lương
     * @return bảng lương sau khi xử lý
     */
    private Payroll lockAuthorizedPayroll(String actor, String payrollId) {
        require(actor, payrollBranchId(payrollId), PAYROLL_MANAGE);
        return payrollRepository.findByIdForUpdate(payrollId)
                .orElseThrow(() -> missing("Không tìm thấy bảng lương."));
    }

    private String payrollBranchId(String payrollId) {
        return payrollRepository.findBranchIdById(payrollId)
                .orElseThrow(() -> missing("Không tìm thấy bảng lương."));
    }

    /**
     * Từ chối thao tác ghi khi kỳ công không còn mở.
     *
     * @param period kỳ chấm công
     */
    private void requireOpen(AttendancePeriod period) {
        if (period.getStatus() != AttendancePeriodStatus.OPEN) {
            throw conflict("Kỳ công đã chốt.");
        }
    }

    /**
     * Lấy quyền công và lương có hiệu lực tại đúng chi nhánh.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param branchId định danh chi nhánh
     * @return danh sách chấm công và tính lương thỏa các điều kiện yêu cầu
     */
    private List<String> branchPermissions(String actor, String branchId) {
        List<String> permissions = accessScopeService.resolveBranchPermissions(actor, branchId, PERMISSIONS)
                .getOrDefault(branchId, List.of());
        if (permissions.isEmpty()) {
            throw new AccessDeniedException("Không có quyền tại chi nhánh.");
        }
        return permissions;
    }

    /**
     * Kiểm tra quyền xem hoặc quản lý công tại chi nhánh.
     *
     * @param permissions các mã quyền đang có hiệu lực
     * @return {@code true} nếu điều kiện kiểm tra được đáp ứng
     */
    private boolean canViewAttendance(List<String> permissions) {
        return permissions.contains(ATTENDANCE_VIEW) || permissions.contains(ATTENDANCE_MANAGE);
    }

    /**
     * Kiểm tra quyền xem hoặc quản lý lương tại chi nhánh.
     *
     * @param permissions các mã quyền đang có hiệu lực
     * @return {@code true} nếu điều kiện kiểm tra được đáp ứng
     */
    private boolean canViewPayroll(List<String> permissions) {
        return permissions.contains(PAYROLL_VIEW) || permissions.contains(PAYROLL_MANAGE);
    }

    /**
     * Từ chối thao tác nếu quyền yêu cầu không có hiệu lực tại chi nhánh.
     *
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param branchId định danh chi nhánh
     * @param permission mã quyền cần kiểm tra
     */
    private void require(String actor, String branchId, String permission) {
        if (!accessScopeService.resolveBranchPermissions(actor, branchId, List.of(permission)).containsKey(branchId)) {
            throw new AccessDeniedException("Không có quyền tại chi nhánh.");
        }
    }

    /**
     * Khởi tạo dòng công gắn với kỳ, nhân viên, ca và nguồn ghi nhận.
     *
     * @param period kỳ chấm công
     * @param employee nhân viên
     * @param shift ca làm được áp dụng
     * @param source nguồn phát sinh dữ liệu
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @return dòng chấm công của nhân viên theo ngày và ca sau khi xử lý
     */
    private AttendanceEntry newEntry(AttendancePeriod period, AttendanceEmployee employee, AttendanceShift shift,
                                     AttendanceEntrySource source, String actor) {
        AttendanceEntry entry = new AttendanceEntry();
        entry.setPeriod(period);
        entry.setEmployee(employee);
        entry.setShift(shift);
        entry.setSource(source);
        entry.setCreatedBy(actor);
        return entry;
    }

    /**
     * Kiểm tra dữ liệu, phạm vi chi nhánh và ca trùng trước khi chấp nhận dòng Excel.
     *
     * @param row dòng dữ liệu cần đọc hoặc đối chiếu
     * @param context kỳ công, quyền và dữ liệu dùng để đối chiếu
     * @param newRows danh sách nhận các dòng công mới hợp lệ
     * @return kết quả kiểm tra từng dòng Excel sau khi xử lý
     */
    private AttendanceImportRowResponse reviewRow(AttendanceWorkbook.SourceRow row, AttendanceImportContext context,
                                                  List<AttendanceEntry> newRows) {
        if (row.error() != null) {
            return reportRow(row, AttendanceImportStatus.ERROR, row.error());
        }
        if (!row.branchCode().isEmpty() && !row.branchCode().equals(context.branchCode())) {
            return reportRow(row, AttendanceImportStatus.ERROR, "Mã chi nhánh trong tệp khác chi nhánh đã chọn.");
        }
        AttendanceEmployee employee = context.employees().get(row.employeeCode());
        AttendanceShift shift = context.shifts().get(row.shiftCode());
        if (employee == null || shift == null) {
            return reportRow(row, AttendanceImportStatus.ERROR,
                    employee == null ? "Mã nhân viên chưa được ánh xạ." : "Mã ca chưa được ánh xạ.");
        }
        PersonDay personDay = new PersonDay(employee.getId(), row.date());
        List<AttendanceEntry> sameDay = context.byDay().computeIfAbsent(personDay, ignored -> new ArrayList<>());
        Optional<AttendanceEntry> sameShift = sameDay.stream()
                .filter(entry -> entry.getShift().getId().equals(shift.getId())).findFirst();
        if (sameShift.isPresent()) {
            return sameValues(row, context.mode(), sameShift.get())
                    ? reportRow(row, AttendanceImportStatus.DUPLICATE, "Ca với cùng dữ liệu đã có.")
                    : reportRow(row, AttendanceImportStatus.ERROR, "Trùng ca nhưng khác giờ công, ký hiệu hoặc hình thức chấm công.");
        }
        AttendanceEntry entry = newEntry(context.period(), employee, shift, AttendanceEntrySource.EXCEL, context.actor());
        try {
            AttendanceSymbol symbol = null;
            if (context.mode() == AttendanceMode.SESSION) {
                symbol = context.symbols().get(row.symbolCode());
                requireSymbol(symbol, null);
            }
            SaveAttendanceEntryRequest request = new SaveAttendanceEntryRequest(null, employee.getId(), shift.getId(),
                    row.date(), row.in(), row.out(), row.breakMinutes(), row.status(), null, context.mode(), row.symbolCode());
            AttendanceRules.apply(entry, request, symbol);
        } catch (BaseException ex) {
            return reportRow(row, AttendanceImportStatus.ERROR, ex.getMessage());
        }
        if (overlaps(entry, sameDay)) {
            return reportRow(row, AttendanceImportStatus.ERROR, "Giờ làm bị chồng với ca khác của nhân viên.");
        }
        // Đưa ca hợp lệ vào danh sách để phát hiện ca trùng ngay trong cùng tệp.
        sameDay.add(entry);
        newRows.add(entry);
        return reportRow(row, AttendanceImportStatus.NEW, null);
    }

    /**
     * Kiểm tra dòng công có trùng ca hoặc chồng thời gian với dữ liệu cùng ngày hay không.
     *
     * @param candidate dòng công cần kiểm tra
     * @param sameDay các dòng công của nhân viên trong cùng ngày
     * @return {@code true} nếu điều kiện kiểm tra được đáp ứng
     */
    private static boolean overlaps(AttendanceEntry candidate, List<AttendanceEntry> sameDay) {
        return candidate.getInTime() != null && sameDay.stream().anyMatch(other ->
                other.getInTime() != null && candidate.getInTime().isBefore(other.getOutTime())
                        && other.getInTime().isBefore(candidate.getOutTime()));
    }

    /**
     * So sánh dữ liệu đã ghi với dòng Excel theo chế độ để nhận diện dòng trùng.
     *
     * @param row dòng dữ liệu cần đọc hoặc đối chiếu
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @param entry dòng công đang xử lý
     * @return {@code true} nếu điều kiện kiểm tra được đáp ứng
     */
    private static boolean sameValues(AttendanceWorkbook.SourceRow row, AttendanceMode mode, AttendanceEntry entry) {
        if (entry.getMode() != mode) {
            return false;
        }
        if (mode == AttendanceMode.SESSION) {
            return row.symbolCode().equals(entry.getSymbolCode());
        }
        return Objects.equals(row.in(), entry.getInTime()) && Objects.equals(row.out(), entry.getOutTime())
                && row.breakMinutes() == entry.getBreakMinutes() && row.status() == entry.getStatus();
    }

    /**
     * Kiểm tra ký hiệu công tồn tại và chỉ cho giữ ký hiệu đã ngừng áp dụng trên dòng cũ.
     *
     * @param symbol ký hiệu công đã tra cứu
     * @param previousCode mã ký hiệu trên dòng công trước khi sửa
     */
    private static void requireSymbol(AttendanceSymbol symbol, String previousCode) {
        if (symbol == null || (!symbol.isActive() && !symbol.getCode().equals(previousCode))) {
            throw invalid("Ký hiệu chưa có hoặc đã ngừng áp dụng tại chi nhánh.");
        }
    }

    /**
     * Chuẩn hóa mã ký hiệu để tra cứu nhất quán.
     *
     * @param value giá trị
     * @return mã ký hiệu để tra cứu nhất quán
     */
    private static String normalizeSymbol(String value) {
        if (value == null || value.isBlank()) {
            throw invalid("Chọn ký hiệu chấm công theo buổi.");
        }
        return AttendanceWorkbook.normalizeCode(value);
    }

    /**
     * Gắn trạng thái và thông báo với số dòng gốc trong Excel.
     *
     * @param row dòng dữ liệu cần đọc hoặc đối chiếu
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param message thông báo
     * @return kết quả kiểm tra từng dòng Excel sau khi xử lý
     */
    private static AttendanceImportRowResponse reportRow(AttendanceWorkbook.SourceRow row, AttendanceImportStatus status,
                                                          String message) {
        return new AttendanceImportRowResponse(row.number(), row.employeeCode(), row.shiftCode(), row.date(), row.in(),
                row.out(), row.breakMinutes(), row.status(), status, message, row.symbolCode());
    }

    /**
     * Lập chỉ mục đối tượng theo mã để đối chiếu từng dòng nhập.
     *
     * @param <T> kiểu của dữ liệu được xử lý
     * @param items các mặt hàng
     * @param code mã
     * @return dữ liệu kết quả được lập chỉ mục theo khóa
     */
    private static <T> Map<String, T> byCode(List<T> items, Function<T, String> code) {
        return items.stream().collect(Collectors.toMap(item -> AttendanceWorkbook.normalizeCode(code.apply(item)), Function.identity()));
    }

    /**
     * Chuẩn hóa và kiểm tra định dạng mã cấu hình chấm công.
     *
     * @param value giá trị
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    private static String validatedCode(String value) {
        String code = AttendanceWorkbook.normalizeCode(value);
        if (code.isBlank() || code.length() > 50) {
            throw invalid("Mã phải có từ 1 đến 50 ký tự.");
        }
        return code;
    }

    /**
     * Chuyển tháng định dạng yyyy-MM thành ngày đầu tháng để tra cứu kỳ công.
     *
     * @param value giá trị
     * @return ngày đầu tiên của tháng yêu cầu
     */
    private static LocalDate parseMonth(String value) {
        try {
            YearMonth month = YearMonth.parse(value);
            if (month.getYear() < 1900 || month.getYear() > 9999) {
                throw invalid("Năm của kỳ công phải từ 1900 đến 9999.");
            }
            return month.atDay(1);
        } catch (DateTimeParseException ex) {
            throw invalid("Kỳ công phải có dạng yyyy-MM.");
        }
    }

    /**
     * Tạo lỗi nghiệp vụ cho dữ liệu không hợp lệ.
     *
     * @param message thông báo
     * @return lỗi nghiệp vụ cho dữ liệu không hợp lệ
     */
    private static BaseException invalid(String message) {
        return new BaseException(ErrorCode.ATTENDANCE_400, message);
    }

    /**
     * Tạo lỗi nghiệp vụ cho bản ghi không tồn tại.
     *
     * @param message thông báo
     * @return lỗi nghiệp vụ cho bản ghi không tồn tại
     */
    private static BaseException missing(String message) {
        return new BaseException(ErrorCode.ATTENDANCE_404, message);
    }

    /**
     * Tạo lỗi nghiệp vụ cho dữ liệu xung đột.
     *
     * @param message thông báo
     * @return lỗi nghiệp vụ cho dữ liệu xung đột
     */
    private static BaseException conflict(String message) {
        return new BaseException(ErrorCode.ATTENDANCE_409, message);
    }

    /**
     * Định nghĩa các thao tác nghiệp vụ khóa nhân viên và ngày làm việc.
     *
     * @param employeeId định danh nhân viên
     * @param date ngày cần xử lý
     */
    private record PersonDay(String employeeId, LocalDate date) {
    }

    /**
     * Định nghĩa các thao tác nghiệp vụ dữ liệu đối chiếu khi nhập chấm công.
     *
     * @param period kỳ chấm công
     * @param actor định danh tài khoản thực hiện yêu cầu
     * @param branchCode mã chi nhánh
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @param employees danh sách hoặc chỉ mục nhân viên được đối chiếu
     * @param shifts danh sách hoặc chỉ mục ca làm việc
     * @param symbols danh sách hoặc chỉ mục ký hiệu công
     * @param byDay các dòng công đã nhóm theo nhân viên và ngày
     */
    private record AttendanceImportContext(AttendancePeriod period, String actor, String branchCode, AttendanceMode mode,
                                           Map<String, AttendanceEmployee> employees, Map<String, AttendanceShift> shifts,
                                           Map<String, AttendanceSymbol> symbols, Map<PersonDay, List<AttendanceEntry>> byDay) {
    }
}
