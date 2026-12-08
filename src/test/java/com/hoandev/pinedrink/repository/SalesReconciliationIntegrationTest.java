package com.hoandev.pinedrink.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.entity.PaymentTransaction;
import com.hoandev.pinedrink.security.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Chạy trên MySQL, Redis và RabbitMQ cô lập với dữ liệu demo từ profile dev. */
@EnabledIfEnvironmentVariable(named = "PINE_RECON_INTEGRATION_TEST", matches = "true")
@SpringBootTest(properties = "app.report.export.async-threshold-rows=5")
@AutoConfigureMockMvc
class SalesReconciliationIntegrationTest {
    private static final String API = "/api/v1/sales-reconciliation";
    private static final String JOBS = "/api/v1/reports/jobs";
    private static final String BRANCH = "54cd7b2e-8a77-431f-84ac-000000000001";
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);
    private static final LocalDate NEXT_DAY = DAY.plusDays(1);

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private ObjectMapper mapper;
    @Autowired private CustomUserDetailsService users;
    @Autowired private OrderRepository orders;
    @Autowired private PaymentTransactionRepository payments;

    @DynamicPropertySource
    static void verifyTestDatabase(DynamicPropertyRegistry registry) {
        String url = System.getenv("SPRING_DATASOURCE_URL");
        if (url == null || !url.matches("jdbc:mysql://(?:127\\.0\\.0\\.1|localhost):\\d+/pine_reconciliation_test(?:\\?.*)?")) {
            throw new IllegalStateException("Cần cấu hình MySQL cục bộ với schema pine_reconciliation_test.");
        }
        registry.add("spring.datasource.url", () -> url);
    }

    @Test
    void approvesCashClosingAndExportsThroughBothRealPaths() throws Exception {
        assertEquals("pine_reconciliation_test", jdbc.queryForObject("SELECT DATABASE()", String.class));
        String orderId = UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO od_order (id, order_code, branch_id, customer_name, customer_phone, status,
                    payment_method, payment_status, subtotal_amount, total_amount, completed_at)
                VALUES (?, 'TEST-RECON-MIDNIGHT', ?, 'Khách demo', '0000000000', 'COMPLETED', 'CASH', 'PAID', 10, 10, ?)
                """, orderId, BRANCH, DAY.atTime(23, 30));
        var transaction = new PaymentTransaction();
        transaction.setOrder(orders.findById(orderId).orElseThrow());
        transaction.setTransactionCode("TEST-RECON-MIDNIGHT");
        transaction.setPaymentMethod("CASH");
        transaction.setProvider("CASH");
        transaction.setAmount(BigDecimal.TEN);
        transaction.setStatus("PAID");
        transaction.setPaidAt(NEXT_DAY.atStartOfDay());
        payments.saveAndFlush(transaction);

        var admin = user(users.loadUserByUsername("admin"));
        mvc.perform(get(API + "/branches").with(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem(BRANCH)));
        mvc.perform(get(dayUrl(DAY) + "/payments").with(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(4));
        mvc.perform(get(dayUrl(NEXT_DAY) + "/payments").with(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].transactionCode").value("TEST-RECON-MIDNIGHT"));

        String amounts = """
                "openingCash":500000,"actualAmounts":{"CASH":2330000,"MOMO":0,"BANK_TRANSFER":220000,"COD":100000},
                "note":"Thiếu tiền mặt 20.000, MoMo đang chờ về tài khoản"
                """;
        submitAndApprove(DAY, amounts);
        mvc.perform(get(dayUrl(DAY)).with(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.closing.channels[0].difference").value(-20000))
                .andExpect(jsonPath("$.data.closing.channels[2].difference").value(-180000));

        mvc.perform(post(API + "/export").with(admin)
                        .contentType(MediaType.APPLICATION_JSON).content(exportBody(DAY, "PDF")))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF));
        submitAndApprove(NEXT_DAY, """
                "openingCash":0,"actualAmounts":{"CASH":10},"note":""
                """);
        var response = mvc.perform(post(API + "/export").with(admin)
                        .contentType(MediaType.APPLICATION_JSON).content(exportBody(NEXT_DAY, "XLSX")))
                .andExpect(status().isAccepted()).andReturn().getResponse();
        String id = mapper.readTree(response.getContentAsString()).path("data").path("id").asText();
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> mvc.perform(get(JOBS + "/" + id).with(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DONE")));
        mvc.perform(get(JOBS + "/" + id + "/download").with(admin))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    private void submitAndApprove(LocalDate date, String amounts) throws Exception {
        var admin = user(users.loadUserByUsername("admin"));
        var overview = mvc.perform(get(dayUrl(date)).with(admin)).andExpect(status().isOk()).andReturn().getResponse();
        String token = mapper.readTree(overview.getContentAsString()).path("data").path("basisToken").asText();
        var submitted = mvc.perform(put(dayUrl(date) + "/closing").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"basisToken\":\"" + token + "\"," + amounts + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("PENDING")).andReturn().getResponse();
        String version = mapper.readTree(submitted.getContentAsString()).path("data").path("version").asText();
        mvc.perform(post(dayUrl(date) + "/approve").param("version", version).with(admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("APPROVED"));
        mvc.perform(post(dayUrl(date) + "/approve").param("version", version).with(admin)).andExpect(status().isConflict());
    }

    private String exportBody(LocalDate end, String format) {
        return """
                {"branchId":"%s","fromDate":"%s","toDate":"%s","fileFormat":"%s"}
                """.formatted(BRANCH, DAY, end, format);
    }

    private String dayUrl(LocalDate date) {
        return API + "/" + BRANCH + "/" + date;
    }
}
