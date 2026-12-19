package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.CashClosing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Đọc phiên đối soát và lịch sử chốt quỹ của chi nhánh. */
public interface CashClosingRepository extends JpaRepository<CashClosing, String> {
    Optional<CashClosing> findByBranchIdAndBusinessDate(String branchId, LocalDate businessDate);

    Page<CashClosing> findByBranchIdAndBusinessDateBetweenOrderByBusinessDateDesc(
            String branchId, LocalDate fromDate, LocalDate toDate, Pageable pageable);

    @EntityGraph(attributePaths = "branch")
    List<CashClosing> findByBranchIdAndStatusAndBusinessDateBetweenAndApprovedAtLessThanEqualOrderByBusinessDateDesc(
            String branchId, String status, LocalDate fromDate, LocalDate toDate, LocalDateTime asOf);

    @Query(value = """
            SELECT COALESCE(SUM(JSON_LENGTH(channels)), 0)
            FROM rp_cash_closing
            WHERE branch_id = :branchId AND status = :status
              AND business_date BETWEEN :fromDate AND :toDate AND approved_at <= :asOf
            """, nativeQuery = true)
    long countExportRows(String branchId, String status, LocalDate fromDate, LocalDate toDate, LocalDateTime asOf);
}
