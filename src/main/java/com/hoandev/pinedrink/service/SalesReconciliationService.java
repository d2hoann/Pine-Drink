package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.request.Report.SubmitClosingRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Report.ReconciliationResponse;
import com.hoandev.pinedrink.repository.result.ReconciliationPayment;

import java.time.LocalDate;
import java.util.List;

/** Đối soát giao dịch và gửi, duyệt phiếu chốt quỹ theo ngày. */
public interface SalesReconciliationService {
    List<ReconciliationResponse.BranchOption> branches(String actor);

    ReconciliationResponse overview(String actor, String branchId, LocalDate date);

    PageResponse<ReconciliationPayment> payments(String actor, String branchId, LocalDate date, int page, int size);

    ReconciliationResponse.Closing submit(String actor, String branchId, LocalDate date, SubmitClosingRequest request);

    ReconciliationResponse.Closing approve(String actor, String branchId, LocalDate date, long version);

    PageResponse<ReconciliationResponse.Closing> history(
            String actor, String branchId, LocalDate from, LocalDate to, int page, int size);

    /** Kiểm tra quyền hiệu lực trên chi nhánh đích. */
    void requirePermission(String actor, String branchId, String permission);
}
