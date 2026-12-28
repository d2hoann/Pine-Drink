package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.PayrollPayment;
import com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollPaymentResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

public interface PayrollPaymentRepository extends JpaRepository<PayrollPayment, String> {
    List<PayrollPayment> findByPayrollLinePayrollIdAndBatchId(String payrollId, String batchId);

    @Query("""
            select new com.hoandev.pinedrink.entity.dto.response.Attendance.PayrollPaymentResponse(
                p.id, p.payrollLine.id, p.amount, p.paidOn, p.method, p.note, p.recordedAt, actor.fullName)
            from PayrollPayment p join p.recordedBy actor
            where p.payrollLine.payroll.id = :payrollId
            order by p.paidOn desc, p.recordedAt desc, p.id desc
            """)
    List<PayrollPaymentResponse> findHistory(String payrollId);

    @Query("""
            select p.payrollLine.id as lineId, sum(p.amount) as amount
            from PayrollPayment p where p.payrollLine.id in :lineIds
            group by p.payrollLine.id
            """)
    List<PaidAmount> sumByLineIds(Collection<String> lineIds);

    @Query("""
            select p.payrollLine.payroll.id as payrollId, sum(p.amount) as amount
            from PayrollPayment p where p.payrollLine.payroll.id in :payrollIds
            group by p.payrollLine.payroll.id
            """)
    List<PayrollPaid> sumByPayrollIds(Collection<String> payrollIds);

    interface PayrollPaid {
        String getPayrollId();
        BigDecimal getAmount();
    }

    interface PaidAmount {
        String getLineId();
        BigDecimal getAmount();
    }
}
