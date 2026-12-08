package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.configuration.JacksonConfig;
import com.hoandev.pinedrink.controller.AttendancePayrollController;
import com.hoandev.pinedrink.entity.dto.response.Attendance.AttendanceImportResponse;
import com.hoandev.pinedrink.entity.dto.request.Attendance.CreateAttendancePeriodRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.RecordPayrollPaymentRequest;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollLineResponse;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollResponse;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceEmployeeRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceEntryRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceRateRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceShiftRequest;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceSymbolRequest;
import com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import com.hoandev.pinedrink.entity.enums.AttendanceEntrySource;
import com.hoandev.pinedrink.entity.enums.PayrollPaymentMethod;
import com.hoandev.pinedrink.mapper.AttendancePayrollMapper;
import com.hoandev.pinedrink.repository.AccountRepository;
import com.hoandev.pinedrink.service.AttendancePayrollService;
import com.hoandev.pinedrink.exception.GlobalExceptionHandler;
import com.hoandev.pinedrink.security.UserPrincipal;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.converter.ResourceHttpMessageConverter;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Kiểm tra tích hợp Flyway và luồng chấm công, tính lương trên cơ sở dữ liệu thử nghiệm. */
@EnabledIfEnvironmentVariable(named = "PINE_ATTENDANCE_MYSQL_URL", matches = "jdbc:mysql://127[.]0[.]0[.]1:13306/pine_drink_attendance_check")
class AttendanceWorkflowTest {
    private static AnnotationConfigApplicationContext context;
    private static JdbcClient jdbc;
    private static AttendancePayrollService service;
    private static String legacyEntryId;
    private static String legacyPayrollLineId;

    /** Định nghĩa các thao tác nghiệp vụ cấu hình giao dịch cho bài kiểm tra tích hợp. */
    @Configuration
    @EnableTransactionManagement
    @EnableMethodSecurity
    @EnableJpaRepositories(basePackageClasses = AccountRepository.class)
    static class Transactions {

        /**
         * Cấu hình EntityManagerFactory cho cơ sở dữ liệu thử nghiệm.
         *
         * @param dataSource nguồn kết nối cơ sở dữ liệu
         * @return giá trị kiểu {@code LocalContainerEntityManagerFactoryBean} dùng cho bước xử lý tiếp theo
         */
        @Bean
        LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
            LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
            factory.setDataSource(dataSource);
            factory.setPackagesToScan("com.hoandev.pinedrink.entity");
            factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
            factory.setJpaPropertyMap(Map.of(
                    "hibernate.hbm2ddl.auto", "validate",
                    "hibernate.physical_naming_strategy",
                    "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy"));
            return factory;
        }

        /**
         * Bật quản lý giao dịch JPA cho ngữ cảnh kiểm tra.
         *
         * @param entityManagerFactory factory tạo EntityManager cho JPA
         * @return giá trị kiểu {@code PlatformTransactionManager} dùng cho bước xử lý tiếp theo
         */
        @Bean
        PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
            return new JpaTransactionManager(entityManagerFactory);
        }
    }

    /** Chuẩn bị dữ liệu và ngữ cảnh trước các ca kiểm tra tích hợp. */
    @BeforeAll
    static void start() {
        var source = new DriverManagerDataSource(
                System.getenv("PINE_ATTENDANCE_MYSQL_URL"),
                System.getenv("PINE_ATTENDANCE_MYSQL_USER"),
                System.getenv("PINE_ATTENDANCE_MYSQL_PASSWORD"));
        jdbc = JdbcClient.create(source);
        Flyway.configure().dataSource(source).locations("classpath:db/migration/legacy").target("17").load().migrate();
        insertLegacyAttendance();
        Flyway.configure().dataSource(source).locations("classpath:db/migration", "classpath:db/dev")
                .placeholders(Map.of("minioPublicUrl", "http://localhost:19000", "minioEndpoint", "http://localhost:19000"))
                .load().migrate();
        context = new AnnotationConfigApplicationContext();
        context.registerBean(DataSource.class, () -> source);
        context.register(Transactions.class, AccessScopeServiceImpl.class, AttendancePayrollMapper.class,
                AttendanceWorkbook.class, AttendancePayrollServiceImpl.class, AttendancePayrollController.class);
        context.refresh();
        service = context.getBean(AttendancePayrollService.class);
    }

    /** Giải phóng ngữ cảnh và tài nguyên sau khi kiểm tra. */
    @AfterAll
    static void stop() {
        if (context != null) context.close();
    }

    /** Kiểm tra nâng cấp dữ liệu công theo giờ và giữ số tiền lương đã ghi. */
    @Test
    void migratesExistingHoursAndKeepsHistoricalPayrollAmounts() {
        var entry = jdbc.sql("SELECT mode, work_minutes, paid_minutes FROM hr_attendance_entry WHERE id = ?")
                .param(legacyEntryId).query().singleRow();
        assertThat(entry).containsEntry("mode", "HOUR");
        assertThat(((Number) entry.get("paid_minutes")).intValue()).isEqualTo(210);
        var payroll = jdbc.sql("SELECT paid_minutes, work_amount, overtime_amount FROM hr_payroll_line WHERE id = ?")
                .param(legacyPayrollLineId).query().singleRow();
        assertThat(((Number) payroll.get("paid_minutes")).intValue()).isEqualTo(210);
        assertThat((BigDecimal) payroll.get("work_amount")).isEqualByComparingTo("210000");
        assertThat((BigDecimal) payroll.get("overtime_amount")).isZero();
    }

    /**
     * Kiểm tra nhập công, chốt kỳ và chỉ sinh một bảng lương truy được nguồn.
     *
     * @throws Exception nếu thao tác phát sinh lỗi cần chuyển cho bên gọi
     */
    @Test
    void importsTimesheetsClosesPeriodAndGeneratesOneTraceablePayroll() throws Exception {
        String branch = branch("Pine Test");
        String admin = account("Payroll Admin");
        String employeeAccount = account("An");
        assign(admin, role("ADMIN"), jdbc.sql("SELECT id FROM ia_scope WHERE scope_type = 'SYSTEM'").query(String.class).single());
        assign(employeeAccount, role("MANAGER"), scope(branch));
        assertThat(service.branches(admin)).anyMatch(option -> option.getId().equals(branch)
                && option.getPermissions().containsAll(List.of("ATTENDANCE_MANAGE", "PAYROLL_MANAGE")));
        assertThat(service.setup(admin, branch).getAccounts()).anyMatch(item -> item.getId().equals(employeeAccount));

        service.saveEmployee(admin, new SaveAttendanceEmployeeRequest(branch, employeeAccount, "001"));
        var jackson = Jackson2ObjectMapperBuilder.json();
        new JacksonConfig().jacksonCustomizer().customize(jackson);
        var mvc = MockMvcBuilders.standaloneSetup(context.getBean(AttendancePayrollController.class))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(jackson.build()),
                        new ResourceHttpMessageConverter())
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        try {
            authenticate(admin, "PERM_ATTENDANCE_MANAGE", "PERM_PAYROLL_MANAGE");
            mvc.perform(put("/api/v1/attendance-payroll/shifts").contentType(MediaType.APPLICATION_JSON).content("""
                    {"branchId":"%s","code":"SANG","name":"Sáng","externalCode":"S1","startTime":"08:00:00","endTime":"12:00:00"}
                    """.formatted(branch))).andExpect(status().isOk());
        } finally {
            SecurityContextHolder.clearContext();
        }
        service.saveShift(admin, new SaveAttendanceShiftRequest(null, branch, "TOI", "Tối", "S2", LocalTime.of(17, 0), LocalTime.of(22, 0)));
        service.saveShift(admin, new SaveAttendanceShiftRequest(null, branch, "TRUA", "Trưa", "S3", LocalTime.of(11, 0), LocalTime.of(15, 0)));
        var setup = service.setup(admin, branch);
        String employee = setup.getEmployees().get(0).getId();
        String shift = setup.getShifts().get(0).getId();
        String period = service.createPeriod(admin, new CreateAttendancePeriodRequest(branch, "2026-11")).getId();
        assertThat(service.createPeriod(admin, new CreateAttendancePeriodRequest(branch, "2026-11")).getId()).isEqualTo(period);
        assertThatThrownBy(() -> service.generate(admin, period)).hasMessageContaining("chốt kỳ công");

        Object[] morning = {"001", "2026-11-05", "S1", "08:00", "12:00", 0, "WORKED"};
        var invalid = AttendanceWorkbookTest.spreadsheet(List.of(
                morning, new Object[]{"001", "2026-11-05", "S2", "17:10", "", 0, "WORKED"}));
        assertThat(service.importFile(admin, period, invalid, AttendanceMode.HOUR, true).getErrorCount()).isEqualTo(1);
        assertThat(service.month(admin, branch, "2026-11").getEntries()).isEmpty();
        var wrongBranch = AttendanceWorkbookTest.spreadsheet(List.<Object[]>of(
                new Object[]{"001", "2026-11-05", "S1", "08:00", "12:00", 0, "WORKED", "OTHER"}));
        assertThat(service.importFile(admin, period, wrongBranch, AttendanceMode.HOUR, true).getRows().get(0).getMessage())
                .contains("khác chi nhánh");
        var valid = AttendanceWorkbookTest.spreadsheet(List.of(
                morning, new Object[]{"001", "2026-11-05", "S2", "17:10", "21:55", 0, "WORKED"}));
        assertThat(service.importFile(admin, period, valid, AttendanceMode.HOUR, false).getNewCount()).isEqualTo(2);
        assertThat(service.month(admin, branch, "2026-11").getEntries()).isEmpty();

        var executor = Executors.newFixedThreadPool(2);
        try {
            Callable<AttendanceImportResponse> importOnce = () -> service.importFile(admin, period, valid, AttendanceMode.HOUR, true);
            var first = executor.submit(importOnce);
            var second = executor.submit(importOnce);
            assertThat(List.of(first.get(10, TimeUnit.SECONDS).getNewCount(), second.get(10, TimeUnit.SECONDS).getNewCount()))
                    .containsExactlyInAnyOrder(2L, 0L);
        } finally {
            executor.shutdownNow();
        }
        assertThat(service.importFile(admin, period, valid, AttendanceMode.HOUR, true).getDuplicateCount()).isEqualTo(2);

        var overlap = AttendanceWorkbookTest.spreadsheet(List.<Object[]>of(
                new Object[]{"001", "2026-11-05", "S3", "11:30", "15:00", 0, "WORKED"}));
        assertThat(service.importFile(admin, period, overlap, AttendanceMode.HOUR, false).getRows().get(0).getMessage()).contains("bị chồng");
        var imported = service.month(admin, branch, "2026-11").getEntries().stream()
                .filter(entry -> entry.getShiftId().equals(shift)).findFirst().orElseThrow();
        service.saveEntry(admin, period, new SaveAttendanceEntryRequest(imported.getId(), employee, shift,
                LocalDate.of(2026, 11, 5), LocalTime.of(8, 0), LocalTime.of(12, 0), 0,
                AttendanceEntryStatus.WORKED, "Đã kiểm tra lại giờ công"));
        assertThat(service.month(admin, branch, "2026-11").getEntries())
                .anySatisfy(entry -> {
                    assertThat(entry.getId()).isEqualTo(imported.getId());
                    assertThat(entry.getSource()).isEqualTo(AttendanceEntrySource.EXCEL);
                    assertThat(entry.getReason()).isEqualTo("Đã kiểm tra lại giờ công");
                    assertThat(entry.getUpdatedBy()).isEqualTo("Payroll Admin");
                });
        service.saveEntry(admin, period, new SaveAttendanceEntryRequest(null, employee, shift, LocalDate.of(2026, 11, 6),
                null, null, 0, AttendanceEntryStatus.ABSENT, null));
        var summary = service.month(admin, branch, "2026-11").getSummary().get(0);
        assertThat(summary.getWorkMinutes()).isEqualTo(525);
        assertThat(summary.getWorkedShifts()).isEqualTo(2);
        assertThat(summary.getAbsentShifts()).isEqualTo(1);

        service.closePeriod(admin, period);
        assertThatThrownBy(() -> service.importFile(admin, period, valid, AttendanceMode.HOUR, true)).hasMessageContaining("đã chốt");
        assertThatThrownBy(() -> service.generate(admin, period)).hasMessageContaining("Thiếu đơn giá").hasMessageContaining("An");
        service.saveRate(admin, new SaveAttendanceRateRequest(branch, employee, "2026-11", BigDecimal.valueOf(25000)));
        service.saveRate(admin, new SaveAttendanceRateRequest(branch, employee, "2026-12", BigDecimal.valueOf(40000)));
        PayrollResponse payroll = service.generate(admin, period);
        PayrollLineResponse line = payroll.getLines().get(0);
        assertThat(line.getHourlyRate()).isEqualByComparingTo("25000");
        assertThat(line.getWorkAmount()).isEqualByComparingTo("218750");
        service.setAllowance(admin, payroll.getId(), line.getId(), BigDecimal.valueOf(100000));
        assertThat(service.generate(admin, period).getId()).isEqualTo(payroll.getId());
        LocalDate paidOn = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        var partialPayment = new RecordPayrollPaymentRequest(UUID.randomUUID(), paidOn, PayrollPaymentMethod.CASH, "Phiếu 01",
                List.of(new RecordPayrollPaymentRequest.Line(line.getId(), new BigDecimal("100000"))));
        assertThatThrownBy(() -> service.recordPayrollPayment(admin, payroll.getId(), partialPayment))
                .hasMessageContaining("Cần xác nhận");
        service.confirmPayroll(admin, payroll.getId());
        assertThatThrownBy(() -> service.setAllowance(admin, payroll.getId(), line.getId(), BigDecimal.ZERO))
                .hasMessageContaining("đã xác nhận");
        service.saveRate(admin, new SaveAttendanceRateRequest(branch, employee, "2026-11", BigDecimal.valueOf(30000)));
        var result = service.month(admin, branch, "2026-11");
        assertThat(result.getPayroll().getTotal()).isEqualByComparingTo("318750");
        assertThat(result.getPeriod().getClosedBy()).isEqualTo("Payroll Admin");
        assertThat(result.getPayroll().getConfirmedBy()).isEqualTo("Payroll Admin");
        assertThat(result.getPayroll().getLines().get(0).getEmployeeId()).isEqualTo(employee);
        assertThat(result.getEntries()).hasSize(3);
        assertThat(service.month(employeeAccount, branch, "2026-11").getPayroll()).isNull();
        assertThat(service.setup(employeeAccount, branch).getRates()).isEmpty();
        assertThatThrownBy(() -> service.payrollPayments(employeeAccount, payroll.getId())).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.recordPayrollPayment(employeeAccount, payroll.getId(), partialPayment))
                .isInstanceOf(AccessDeniedException.class);

        try {
            authenticate(admin, "PERM_ATTENDANCE_MANAGE", "PERM_PAYROLL_MANAGE");
            String paymentUrl = "/api/v1/attendance-payroll/payroll/{payrollId}/payments";
            String partialBody = """
                    {"batchId":"%s","paidOn":"%s","method":"CASH","note":"Phiếu 01",
                     "lines":[{"lineId":"%s","amount":100000}]}
                    """.formatted(partialPayment.batchId(), paidOn, line.getId());
            for (int attempt = 0; attempt < 2; attempt++) {
                mvc.perform(post(paymentUrl, payroll.getId()).contentType(MediaType.APPLICATION_JSON).content(partialBody))
                        .andExpect(status().isOk());
            }
            mvc.perform(get(paymentUrl, payroll.getId()))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1))
                    .andExpect(jsonPath("$.data[0].amount").value(100000))
                    .andExpect(jsonPath("$.data[0].recordedBy").value("Payroll Admin"));
            mvc.perform(post(paymentUrl, payroll.getId()).contentType(MediaType.APPLICATION_JSON)
                            .content(partialBody.replace("100000", "50000")))
                    .andExpect(status().isConflict());
            String excessBody = partialBody.replace(partialPayment.batchId().toString(), id()).replace("100000", "218751");
            mvc.perform(post(paymentUrl, payroll.getId()).contentType(MediaType.APPLICATION_JSON).content(excessBody))
                    .andExpect(status().isConflict());
            String finalBody = excessBody.replace("218751", "218750").replace("\"CASH\"", "\"BANK_TRANSFER\"");
            mvc.perform(post(paymentUrl, payroll.getId()).contentType(MediaType.APPLICATION_JSON).content(finalBody))
                    .andExpect(status().isOk());
            assertThat(service.payrollPayments(admin, payroll.getId())).hasSize(2)
                    .extracting(payment -> payment.amount().longValueExact()).containsExactlyInAnyOrder(100000L, 218750L);
            mvc.perform(get("/api/v1/attendance-payroll/month").param("branchId", branch).param("month", "2026-11")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.payroll.total").value(318750));
            mvc.perform(post("/api/v1/attendance-payroll/periods/{periodId}/payroll", "missing"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.errorCode").value("ATTENDANCE_404"));
            mvc.perform(put("/api/v1/attendance-payroll/payroll/{payrollId}/lines/{lineId}",
                            payroll.getId(), line.getId())
                            .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":0}"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.errorCode").value("ATTENDANCE_409"))
                    .andExpect(jsonPath("$.message").value("Bảng lương đã xác nhận."));
            mvc.perform(get("/api/v1/attendance-payroll/import-template"))
                    .andExpect(status().isOk()).andExpect(header().string("Content-Disposition",
                            "attachment; filename=\"cham-cong-theo-gio.xlsx\""))
                    .andExpect(content().bytes(service.importTemplate(AttendanceMode.HOUR).getContentAsByteArray()));
            mvc.perform(get("/api/v1/attendance-payroll/import-template").param("mode", "SESSION"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Disposition", "attachment; filename=\"cham-cong-theo-buoi.xlsx\""))
                    .andExpect(content().bytes(service.importTemplate(AttendanceMode.SESSION).getContentAsByteArray()));
            authenticate(employeeAccount, "PERM_ATTENDANCE_MANAGE");
            mvc.perform(post("/api/v1/attendance-payroll/periods/{periodId}/payroll", period))
                    .andExpect(status().isForbidden());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** Kiểm tra dữ liệu công mẫu đã nạp qua Flyway có thể đọc từ dịch vụ. */
    @Test
    void readsExistingAttendanceSeededByFlyway() {
        String admin = account("Demo Reader");
        assign(admin, role("ADMIN"), jdbc.sql("SELECT id FROM ia_scope WHERE scope_type = 'SYSTEM'").query(String.class).single());
        var branch = service.branches(admin).stream().filter(item -> item.getCode().equals("DEMO-CC"))
                .findFirst().orElseThrow();
        var setup = service.setup(admin, branch.getId());
        assertThat(setup.getEmployees()).hasSize(3);
        assertThat(setup.getShifts()).hasSize(2);
        assertThat(setup.getRates()).hasSize(3);
        var month = service.month(admin, branch.getId(), "2026-11");
        assertThat(month.getEntries()).hasSize(11);
        assertThat(month.getEntries()).filteredOn(entry -> entry.getMode() == AttendanceMode.SESSION).hasSize(4);
        assertThat(setup.getSymbols()).extracting("code").containsExactly("LC", "NC", "NP", "V");
        assertThat(month.getSummary()).anySatisfy(row -> {
            assertThat(row.getExternalCode()).isEqualTo("DEMO01");
            assertThat(row.getHourlyMinutes()).isEqualTo(525);
            assertThat(row.getSessionUnits()).isEqualByComparingTo("1");
        });
    }

    /**
     * Kiểm tra công theo buổi, tăng ca và quy tắc tính được lưu trên dòng công.
     *
     * @throws Exception nếu thao tác phát sinh lỗi cần chuyển cho bên gọi
     */
    @Test
    void calculatesSessionCreditsAndOvertimeAndKeepsRecordedRules() throws Exception {
        String branch = branch("Hai hình thức chấm công");
        String admin = account("Attendance Admin");
        String staff = account("Nhân viên thử nghiệm");
        assign(admin, role("ADMIN"), jdbc.sql("SELECT id FROM ia_scope WHERE scope_type = 'SYSTEM'").query(String.class).single());
        assign(staff, role("MANAGER"), scope(branch));
        service.saveEmployee(admin, new SaveAttendanceEmployeeRequest(branch, staff, "NV01"));
        service.saveShift(admin, new SaveAttendanceShiftRequest(null, branch, "SANG", "Ca sáng", "S1",
                LocalTime.of(8, 0), LocalTime.of(12, 0), 30, 5, 15, 150));
        var symbol = new SaveAttendanceSymbolRequest();
        symbol.setBranchId(branch);
        symbol.setCode("N50");
        symbol.setName("Nửa buổi hưởng 50%");
        symbol.setSessionUnits(new BigDecimal("0.5"));
        symbol.setPaidPercent(50);
        symbol.setWorked(true);
        symbol.setActive(true);
        service.saveSymbol(admin, symbol);
        symbol.setCode("NP");
        symbol.setName("Nghỉ hưởng lương");
        symbol.setSessionUnits(BigDecimal.ONE);
        symbol.setPaidPercent(100);
        symbol.setWorked(false);
        service.saveSymbol(admin, symbol);
        var setup = service.setup(admin, branch);
        String employee = setup.getEmployees().get(0).getId();
        String shift = setup.getShifts().get(0).getId();
        String period = service.createPeriod(admin, new CreateAttendancePeriodRequest(branch, "2026-11")).getId();
        service.saveEntry(admin, period, new SaveAttendanceEntryRequest(null, employee, shift, LocalDate.of(2026, 11, 5),
                null, null, 0, AttendanceEntryStatus.WORKED, null, AttendanceMode.SESSION, "N50", 30));
        assertThat(service.month(admin, branch, "2026-11").getEntries()).singleElement().satisfies(entry -> {
            assertThat(entry.getOutTime()).isEqualTo(LocalTime.of(12, 30));
            assertThat(entry.getOvertimeMinutes()).isEqualTo(30);
            assertThat(entry.getPaidMinutes()).isEqualTo(83);
        });
        assertThatThrownBy(() -> service.saveEntry(admin, period, new SaveAttendanceEntryRequest(null, employee, shift,
                LocalDate.of(2026, 11, 9), null, null, 0, AttendanceEntryStatus.WORKED, null, AttendanceMode.SESSION, "NP", 30)))
                .hasMessageContaining("ký hiệu có làm");
        assertThatThrownBy(() -> service.saveEntry(admin, period, new SaveAttendanceEntryRequest(null, employee, shift,
                LocalDate.of(2026, 11, 9), null, null, 0, AttendanceEntryStatus.WORKED, null, AttendanceMode.SESSION, "N50", 720)))
                .hasMessageContaining("cùng ngày");
        assertThatThrownBy(() -> service.saveEntry(admin, period, new SaveAttendanceEntryRequest(null, employee, shift,
                LocalDate.of(2026, 11, 5), LocalTime.of(8, 0), LocalTime.of(12, 0), 30, AttendanceEntryStatus.WORKED, null)))
                .hasMessageContaining("đã có bản ghi");
        var workbook = AttendanceWorkbookTest.spreadsheet(AttendanceWorkbook.SESSION_HEADERS,
                List.<Object[]>of(new Object[]{"NV01", "2026-11-06", "S1", "NP"}));
        assertThat(service.importFile(admin, period, workbook, AttendanceMode.SESSION, false).getNewCount()).isEqualTo(1);
        assertThat(service.importFile(admin, period, workbook, AttendanceMode.SESSION, true).getNewCount()).isEqualTo(1);
        assertThat(service.importFile(admin, period, workbook, AttendanceMode.SESSION, true).getDuplicateCount()).isEqualTo(1);
        service.saveEntry(admin, period, new SaveAttendanceEntryRequest(null, employee, shift, LocalDate.of(2026, 11, 7),
                LocalTime.of(8, 7), LocalTime.of(13, 0), 30, AttendanceEntryStatus.WORKED, null));
        service.saveEntry(admin, period, new SaveAttendanceEntryRequest(null, employee, shift, LocalDate.of(2026, 11, 8),
                LocalTime.of(8, 4), LocalTime.of(11, 44), 30, AttendanceEntryStatus.WORKED, null));
        symbol.setActive(false);
        symbol.setPaidPercent(0);
        service.saveSymbol(admin, symbol);
        assertThatThrownBy(() -> service.saveEntry(admin, period, new SaveAttendanceEntryRequest(null, employee, shift,
                LocalDate.of(2026, 11, 9), null, null, 0, AttendanceEntryStatus.WORKED, null, AttendanceMode.SESSION, "NP")))
                .hasMessageContaining("ngừng áp dụng");
        var summary = service.month(admin, branch, "2026-11").getSummary().get(0);
        assertThat(summary.getSessionUnits()).isEqualByComparingTo("1.50");
        assertThat(summary.getHourlyMinutes()).isEqualTo(453);
        assertThat(summary.getPaidMinutes()).isEqualTo(746);
        assertThat(summary.getLateMinutes()).isEqualTo(7);
        assertThat(summary.getEarlyMinutes()).isEqualTo(16);
        assertThat(summary.getOvertimeMinutes()).isEqualTo(68);
        service.closePeriod(admin, period);
        service.saveRate(admin, new SaveAttendanceRateRequest(branch, employee, "2026-11", BigDecimal.valueOf(60_000)));
        var line = service.generate(admin, period).getLines().get(0);
        assertThat(line.getWorkAmount()).isEqualByComparingTo("678000");
        assertThat(line.getOvertimeAmount()).isEqualByComparingTo("102000");
        assertThat(line.getTotal()).isEqualByComparingTo("780000");
    }

    /** Kiểm tra quyền của các chi nhánh khác nhau không được gộp khi thao tác công và lương. */
    @Test
    void grantsCannotBeCombinedAcrossBranches() {
        String a = branch("Quỹ A");
        String b = branch("Quỹ B");
        String mixedActor = account("Mixed Access");
        String payrollReader = id();
        jdbc.sql("INSERT INTO ia_role(id, code, name) VALUES (?, ?, ?)").params(payrollReader, payrollReader, "PayrollResponse Reader").update();
        jdbc.sql("""
                INSERT INTO ia_role_permission(id, role_id, permission_id)
                SELECT UUID(), ?, id FROM ia_permission WHERE code = 'PAYROLL_VIEW'
                """).param(payrollReader).update();
        assign(mixedActor, payrollReader, scope(a));
        assign(mixedActor, role("MANAGER"), scope(b));
        String expiredScope = scope(branch("Expired Branch"));
        assign(mixedActor, role("ADMIN"), expiredScope);
        jdbc.sql("UPDATE ia_account_role_assignment SET expires_at = ? WHERE account_id = ? AND scope_id = ?")
                .params(LocalDateTime.now().minusMinutes(5), mixedActor, expiredScope).update();
        assertThat(service.branches(mixedActor)).hasSize(2);
        assertThat(service.branches(mixedActor)).anyMatch(item -> item.getId().equals(a) && item.getPermissions().equals(List.of("PAYROLL_VIEW")));
        assertThat(service.branches(mixedActor)).anyMatch(item -> item.getId().equals(b)
                && item.getPermissions().contains("ATTENDANCE_MANAGE") && !item.getPermissions().contains("PAYROLL_VIEW"));
        assertThatThrownBy(() -> service.createPeriod(mixedActor, new CreateAttendancePeriodRequest(a, "2026-11")))
                .isInstanceOf(AccessDeniedException.class);
        String periodB = service.createPeriod(mixedActor, new CreateAttendancePeriodRequest(b, "2026-11")).getId();
        assertThatThrownBy(() -> service.generate(mixedActor, periodB)).isInstanceOf(AccessDeniedException.class);
    }

    /**
     * Tạo chi nhánh dùng cho dữ liệu kiểm tra.
     *
     * @param name tên
     * @return chi nhánh dùng cho dữ liệu kiểm tra
     */
    private static String branch(String name) {
        String id = id();
        jdbc.sql("INSERT INTO ce_branch(id, code, name) VALUES (?, ?, ?)").params(id, id, name).update();
        return id;
    }

    /** Ghi dữ liệu công dạng cũ để kiểm tra migration. */
    private static void insertLegacyAttendance() {
        String branch = branch("Chi nhánh trước V18");
        String account = account("Nhân viên trước V18");
        String employee = id();
        String shift = id();
        String period = id();
        String payroll = id();
        legacyEntryId = id();
        legacyPayrollLineId = id();
        jdbc.sql("INSERT INTO hr_employee(id, branch_id, account_id, external_code) VALUES (?, ?, ?, 'V17')")
                .params(employee, branch, account).update();
        jdbc.sql("""
                INSERT INTO hr_shift(id, branch_id, code, name, external_code, start_time, end_time)
                VALUES (?, ?, 'V17', 'Ca V17', 'V17', '08:00:00', '12:00:00')
                """).params(shift, branch).update();
        jdbc.sql("INSERT INTO hr_attendance_period(id, branch_id, period_month, status) VALUES (?, ?, '2026-10-01', 'CLOSED')")
                .params(period, branch).update();
        jdbc.sql("""
                INSERT INTO hr_attendance_entry(id, period_id, employee_id, shift_id, work_date, in_time, out_time,
                    break_minutes, work_minutes, status, source, created_by)
                VALUES (?, ?, ?, ?, '2026-10-01', '08:00:00', '12:00:00', 30, 210, 'WORKED', 'MANUAL', ?)
                """).params(legacyEntryId, period, employee, shift, account).update();
        jdbc.sql("INSERT INTO hr_payroll(id, period_id, status, created_by) VALUES (?, ?, 'CONFIRMED', ?)")
                .params(payroll, period, account).update();
        jdbc.sql("""
                INSERT INTO hr_payroll_line(id, payroll_id, employee_id, employee_name, employee_code, work_minutes,
                    hourly_rate, work_amount)
                VALUES (?, ?, ?, 'Nhân viên trước V18', 'V17', 210, 60000, 210000)
                """).params(legacyPayrollLineId, payroll, employee).update();
    }

    /**
     * Tạo tài khoản phục vụ kiểm tra dữ liệu hoặc quyền.
     *
     * @param name tên
     * @return tài khoản phục vụ kiểm tra dữ liệu hoặc quyền
     */
    private static String account(String name) {
        String id = id();
        jdbc.sql("INSERT INTO ia_account(id, username, password, full_name, email) VALUES (?, ?, ?, ?, ?)")
                .params(id, id, "test-only", name, id + "@example.test").update();
        return id;
    }

    /**
     * Xác định vai trò dùng trong ca kiểm tra quyền.
     *
     * @param code mã
     * @return giá trị kiểu {@code String} dùng cho bước xử lý tiếp theo
     */
    private static String role(String code) {
        return jdbc.sql("SELECT id FROM ia_role WHERE code = ?").param(code).query(String.class).single();
    }

    /**
     * Tạo phạm vi quyền của chi nhánh dùng trong ca kiểm tra.
     *
     * @param branch chi nhánh
     * @return phạm vi quyền của chi nhánh dùng trong ca kiểm tra
     */
    private static String scope(String branch) {
        String id = id();
        jdbc.sql("INSERT INTO ia_scope(id, scope_type, branch_id) VALUES (?, 'BRANCH', ?)").params(id, branch).update();
        return id;
    }

    /**
     * Gán chấm công Workflow Test theo yêu cầu.
     *
     * @param account tài khoản
     * @param role vai trò
     * @param scope phạm vi phân quyền
     */
    private static void assign(String account, String role, String scope) {
        jdbc.sql("INSERT INTO ia_account_role_assignment(id, account_id, role_id, scope_id) VALUES (?, ?, ?, ?)")
                .params(id(), account, role, scope).update();
    }

    /**
     * Sinh định danh cho dữ liệu kiểm tra.
     *
     * @return giá trị kiểu {@code String} dùng cho bước xử lý tiếp theo
     */
    private static String id() {
        return UUID.randomUUID().toString();
    }

    /**
     * Thiết lập tài khoản thực hiện thao tác trong ca kiểm tra.
     *
     * @param id định danh chấm công Workflow Test
     * @param permissions các mã quyền đang có hiệu lực
     */
    private static void authenticate(String id, String... permissions) {
        var authorities = java.util.Arrays.stream(permissions).map(SimpleGrantedAuthority::new)
                .map(org.springframework.security.core.GrantedAuthority.class::cast).toList();
        var principal = new UserPrincipal(id, id, null, "", "ACTIVE", authorities);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities));
    }
}
