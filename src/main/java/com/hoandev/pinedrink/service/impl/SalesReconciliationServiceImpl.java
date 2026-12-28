package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Account;
import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.CashClosing;
import com.hoandev.pinedrink.entity.dto.request.Report.SubmitClosingRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Report.ReconciliationResponse;
import com.hoandev.pinedrink.entity.enums.ReconciliationChannel;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.repository.AccountRepository;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.CashClosingRepository;
import com.hoandev.pinedrink.repository.PaymentTransactionRepository;
import com.hoandev.pinedrink.repository.custom.Impl.ReconciliationQueryRepository;
import com.hoandev.pinedrink.repository.result.ReconciliationPayment;
import com.hoandev.pinedrink.repository.result.ReconciliationTotal;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.SalesReconciliationService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.hoandev.pinedrink.entity.enums.ReconciliationChannel.CASH;
import static com.hoandev.pinedrink.utils.Constants.*;

/** Kiểm tra quyền chi nhánh, tính chênh lệch và lưu số liệu được duyệt. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesReconciliationServiceImpl implements SalesReconciliationService {
    private static final String PENDING = "PENDING";
    static final String APPROVED = "APPROVED";
    private static final String STALE = "Dữ liệu đã thay đổi. Vui lòng tải lại trước khi tiếp tục.";
    private static final List<String> PERMISSIONS = List.of(RECONCILIATION_VIEW, RECONCILIATION_SUBMIT, RECONCILIATION_APPROVE);

    private final BranchRepository branchRepository;
    private final AccountRepository accountRepository;
    private final CashClosingRepository closingRepository;
    private final PaymentTransactionRepository paymentRepository;
    private final ReconciliationQueryRepository reconciliationQuery;
    private final AccessScopeService accessScopeService;

    @Override
    public List<ReconciliationResponse.BranchOption> branches(String actor) {
        var permissions = accessScopeService.resolveBranchPermissions(actor, null, PERMISSIONS);
        return branchRepository.findAllById(permissions.keySet()).stream()
                .filter(branch -> permissions.get(branch.getId()).contains(RECONCILIATION_VIEW))
                .sorted(Comparator.comparing(Branch::getCode))
                .map(branch -> new ReconciliationResponse.BranchOption(branch.getId(), branch.getCode(),
                        branch.getName(), permissions.get(branch.getId()).contains(RECONCILIATION_SUBMIT),
                        permissions.get(branch.getId()).contains(RECONCILIATION_APPROVE)))
                .toList();
    }

    @Override
    public ReconciliationResponse overview(String actor, String branchId, LocalDate date) {
        requirePermission(actor, branchId, RECONCILIATION_VIEW);
        validateDate(date);
        var totals = reconciliationQuery.findTotals(branchId, date);
        var closing = closingRepository.findByBranchIdAndBusinessDate(branchId, date).orElse(null);
        return new ReconciliationResponse(totals, basisToken(totals), closing == null ? null : toResponse(closing),
                closing != null && !sameTransactions(closing, totals));
    }

    @Override
    public PageResponse<ReconciliationPayment> payments(String actor, String branchId, LocalDate date, int page, int size) {
        requirePermission(actor, branchId, RECONCILIATION_VIEW);
        validateDate(date);
        return PageResponse.from(paymentRepository.findReconciliationPayments(
                branchId, date.atStartOfDay(), date.plusDays(1).atStartOfDay(), pageRequest(page, size)));
    }

    @Override
    @Transactional
    public ReconciliationResponse.Closing submit(String actor, String branchId, LocalDate date, SubmitClosingRequest request) {
        requirePermission(actor, branchId, RECONCILIATION_SUBMIT);
        validateDate(date);
        var closing = closingRepository.findByBranchIdAndBusinessDate(branchId, date).orElseGet(CashClosing::new);
        checkEditable(closing, request.version());
        var totals = reconciliationQuery.findTotals(branchId, date);
        if (!basisToken(totals).equals(request.basisToken())) {
            throw new BaseException(ErrorCode.RECONCILIATION_409, STALE);
        }

        var byChannel = totals.stream().collect(Collectors.toMap(ReconciliationTotal::channel, total -> total));
        var submittedAmounts = request.actualAmounts();
        var amounts = new ArrayList<CashClosing.Channel>();
        for (var channel : ReconciliationChannel.values()) {
            var total = byChannel.get(channel.name());
            BigDecimal actual = submittedAmounts.get(channel);
            if (actual == null && total == null && channel != CASH) {
                continue;
            }
            if (actual == null) {
                throw new BaseException(ErrorCode.RECONCILIATION_400, "Vui lòng nhập số thực nhận cho kênh " + channel.getLabel());
            }
            BigDecimal paid = total == null ? BigDecimal.ZERO : total.paidAmount();
            BigDecimal expected = channel == CASH ? paid.add(request.openingCash()) : paid;
            long count = total == null ? 0 : total.transactionCount();
            amounts.add(new CashClosing.Channel(channel, count, paid, expected, actual, actual.subtract(expected)));
        }
        String note = request.note() == null ? "" : request.note().strip();
        if (note.isEmpty() && amounts.stream().anyMatch(row -> row.difference().signum() != 0)) {
            throw new BaseException(ErrorCode.RECONCILIATION_400, "Vui lòng ghi lý do chênh lệch trước khi gửi duyệt.");
        }

        if (closing.getId() == null) {
            closing.setBranch(branchRepository.findById(branchId)
                    .orElseThrow(() -> new BaseException(ErrorCode.BRANCH_001)));
            closing.setBusinessDate(date);
            closing.setCreatedBy(actor);
        }
        closing.setOpeningCash(request.openingCash());
        closing.setChannels(amounts);
        closing.setNote(note);
        closing.setStatus(PENDING);
        closing.setUpdatedBy(actor);
        closing.setSubmittedByName(actorName(actor));
        closing.setSubmittedAt(LocalDateTime.now());
        return toResponse(save(closing));
    }

    @Override
    @Transactional
    public ReconciliationResponse.Closing approve(String actor, String branchId, LocalDate date, long version) {
        requirePermission(actor, branchId, RECONCILIATION_APPROVE);
        validateDate(date);
        var closing = closingRepository.findByBranchIdAndBusinessDate(branchId, date)
                .orElseThrow(() -> new BaseException(ErrorCode.RECONCILIATION_404, "Chưa có phiếu chốt quỹ để duyệt."));
        checkEditable(closing, version);
        if (!sameTransactions(closing, reconciliationQuery.findTotals(branchId, date))) {
            throw new BaseException(ErrorCode.RECONCILIATION_409, "Giao dịch trong ngày đã thay đổi. Cần cập nhật và gửi duyệt lại.");
        }
        closing.setStatus(APPROVED);
        closing.setApprovedAt(LocalDateTime.now());
        closing.setApprovedBy(actor);
        closing.setApprovedByName(actorName(actor));
        return toResponse(save(closing));
    }

    @Override
    public PageResponse<ReconciliationResponse.Closing> history(
            String actor, String branchId, LocalDate from, LocalDate to, int page, int size) {
        requirePermission(actor, branchId, RECONCILIATION_VIEW);
        validateRange(from, to);
        return PageResponse.from(closingRepository.findByBranchIdAndBusinessDateBetweenOrderByBusinessDateDesc(
                branchId, from, to, pageRequest(page, size)).map(this::toResponse));
    }

    @Override
    public void requirePermission(String actor, String branchId, String permission) {
        if (branchId == null || branchId.isBlank()) {
            throw new BaseException(ErrorCode.RECONCILIATION_400, "Vui lòng chọn chi nhánh.");
        }
        var permissions = accessScopeService.resolveBranchPermissions(actor, branchId, PERMISSIONS)
                .getOrDefault(branchId, List.of());
        if (!permissions.contains(RECONCILIATION_VIEW) || !permissions.contains(permission)) {
            throw new BaseException(ErrorCode.AUTH_007);
        }
    }

    static void validateRange(LocalDate from, LocalDate to) {
        validateDate(to);
        if (from == null || from.isAfter(to) || from.plusDays(365).isBefore(to)) {
            throw new BaseException(ErrorCode.RECONCILIATION_400, "Chọn khoảng ngày hợp lệ, tối đa 366 ngày.");
        }
    }

    private static void validateDate(LocalDate date) {
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new BaseException(ErrorCode.RECONCILIATION_400, "Ngày đối soát phải từ hôm nay trở về trước.");
        }
    }

    private PageRequest pageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BaseException(ErrorCode.COM_004);
        }
        return PageRequest.of(page, size);
    }

    private void checkEditable(CashClosing closing, Long version) {
        if (APPROVED.equals(closing.getStatus())) {
            throw new BaseException(ErrorCode.RECONCILIATION_409, "Phiếu đã duyệt và đã khóa số liệu.");
        }
        if (!Objects.equals(closing.getVersion(), version)) {
            throw new BaseException(ErrorCode.RECONCILIATION_409, STALE);
        }
    }

    private CashClosing save(CashClosing closing) {
        boolean creating = closing.getId() == null;
        try {
            return closingRepository.saveAndFlush(closing);
        } catch (OptimisticLockingFailureException e) {
            throw new BaseException(ErrorCode.RECONCILIATION_409, STALE);
        } catch (DataIntegrityViolationException e) {
            if (creating && e.getMostSpecificCause() instanceof java.sql.SQLException sql && sql.getErrorCode() == 1062) {
                throw new BaseException(ErrorCode.RECONCILIATION_409, STALE);
            }
            throw e;
        }
    }

    private String actorName(String actor) {
        Account account = accountRepository.findById(actor)
                .orElseThrow(() -> new BaseException(ErrorCode.AUTH_012));
        return account.getFullName() == null || account.getFullName().isBlank()
                ? account.getUsername() : account.getFullName();
    }

    private boolean sameTransactions(CashClosing closing, List<ReconciliationTotal> totals) {
        var saved = closing.getChannels().stream().filter(row -> row.transactionCount() > 0)
                .map(row -> new ReconciliationTotal(row.channel().name(), row.transactionCount(), row.paidAmount()))
                .toList();
        return basisToken(totals).equals(basisToken(saved));
    }

    private String basisToken(List<ReconciliationTotal> totals) {
        String basis = totals.stream().sorted(Comparator.comparing(ReconciliationTotal::channel))
                .map(row -> row.channel() + ":" + row.transactionCount() + ":" + row.paidAmount().stripTrailingZeros())
                .collect(Collectors.joining("|"));
        return UUID.nameUUIDFromBytes(basis.getBytes(StandardCharsets.UTF_8)).toString();
    }

    private ReconciliationResponse.Closing toResponse(CashClosing closing) {
        return new ReconciliationResponse.Closing(closing.getId(), closing.getBusinessDate(), closing.getStatus(),
                closing.getVersion(), closing.getOpeningCash(), closing.getChannels(), closing.getNote(),
                closing.getSubmittedByName(), closing.getSubmittedAt(),
                closing.getApprovedByName(), closing.getApprovedAt());
    }
}
