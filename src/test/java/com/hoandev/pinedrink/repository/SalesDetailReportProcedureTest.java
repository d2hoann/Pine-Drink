package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;
import com.hoandev.pinedrink.security.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.report.export.async-threshold-rows=3")
@AutoConfigureMockMvc
@Transactional
class SalesDetailReportProcedureTest {
    private static final String REPORT_API = "/api/v1/reports/sales-detail";

    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private OrderRepository orderRepository;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private MockMvc mockMvc;

    @Test
    void completedOrderAppearsInPreviewAndExports() throws Exception {
        String branchId = jdbcTemplate.queryForObject(
                "SELECT id FROM ce_branch ORDER BY created_at LIMIT 1", String.class);
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String orderId = UUID.randomUUID().toString();
        String orderCode = "TEST-RP-" + suffix;
        LocalDate reportDate = LocalDate.of(2001, 1, 1);

        jdbcTemplate.update("""
                INSERT INTO od_order (
                    id, order_code, branch_id, customer_name, customer_phone,
                    order_type, status, payment_method, payment_status,
                    subtotal_amount, discount_amount, delivery_fee, total_amount, completed_at
                ) VALUES (?, ?, ?, 'Khách kiểm thử', '0900000000', 'PICKUP', 'COMPLETED',
                    'CASH', 'PAID', 50000, 0, 0, 50000, ?)
                """, orderId, orderCode, branchId, LocalDateTime.of(2001, 1, 1, 12, 0));
        addItem(orderId);

        List<SalesDetailReportResult> rows = orderRepository.findSalesDetailReport(
                branchId, reportDate, reportDate, null, 0, 100);

        SalesDetailReportResult result = rows.stream()
                .filter(row -> orderCode.equals(row.getOrderCode()))
                .findFirst()
                .orElseThrow();
        assertEquals(new BigDecimal("50000.00"), result.getLineTotal());
        assertTrue(result.getTotalRows() >= 1);

        var admin = user(userDetailsService.loadUserByUsername("admin"));
        String body = """
                {"branchId":"%s","fromDate":"%s","toDate":"%s","fileFormat":"%s"}
                """;
        String pdfRequest = body.formatted(branchId, reportDate, reportDate, "PDF");
        String xlsxRequest = body.formatted(branchId, reportDate, reportDate, "XLSX");
        mockMvc.perform(post(REPORT_API + "/preview?size=100").with(admin)
                        .contentType(MediaType.APPLICATION_JSON).content(pdfRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[*].orderCode", hasItem(orderCode)));

        mockMvc.perform(post(REPORT_API + "/export").with(admin)
                        .contentType(MediaType.APPLICATION_JSON).content(pdfRequest))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
        mockMvc.perform(post(REPORT_API + "/export").with(admin)
                        .contentType(MediaType.APPLICATION_JSON).content(xlsxRequest))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

        addItem(orderId);
        addItem(orderId);
        mockMvc.perform(post(REPORT_API + "/export").with(admin)
                        .contentType(MediaType.APPLICATION_JSON).content(xlsxRequest))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.id").isString())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.fileFormat").value("XLSX"))
                .andExpect(jsonPath("$.data.branchId").value(branchId));

        mockMvc.perform(get("/api/v1/reports/jobs").with(admin)
                        .param("reportType", "SALES_DETAIL").param("fileFormat", "XLSX").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[*].branchId", hasItem(branchId)));
    }

    private void addItem(String orderId) {
        jdbcTemplate.update("""
                INSERT INTO od_order_item (
                    id, order_id, product_code, product_name, quantity,
                    sugar_level, ice_level, unit_price, total_price
                ) VALUES (?, ?, 'TEST-SP', 'Sản phẩm kiểm thử', 2, 'NORMAL', 'NORMAL', 25000, 50000)
                """, UUID.randomUUID().toString(), orderId);
    }
}
