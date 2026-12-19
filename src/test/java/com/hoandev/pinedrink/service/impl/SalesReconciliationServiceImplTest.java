package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Account;
import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.CashClosing;
import com.hoandev.pinedrink.entity.dto.request.Report.SubmitClosingRequest;
import com.hoandev.pinedrink.entity.enums.ReconciliationChannel;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.repository.AccountRepository;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.CashClosingRepository;
import com.hoandev.pinedrink.repository.PaymentTransactionRepository;
import com.hoandev.pinedrink.repository.custom.Impl.ReconciliationQueryRepository;
import com.hoandev.pinedrink.repository.result.ReconciliationTotal;
import com.hoandev.pinedrink.service.AccessScopeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.hoandev.pinedrink.entity.enums.ReconciliationChannel.CASH;
import static com.hoandev.pinedrink.entity.enums.ReconciliationChannel.MOMO;
import static com.hoandev.pinedrink.utils.Constants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalesReconciliationServiceImplTest {
    private static final String BRANCH = "branch-1";
    private static final String ACTOR = "account-1";
    private static final LocalDate DATE = LocalDate.of(2020, 8, 10);
    private static final List<String> PERMISSIONS = List.of(RECONCILIATION_VIEW, RECONCILIATION_SUBMIT, RECONCILIATION_APPROVE);
    private static final List<ReconciliationTotal> TOTALS = List.of(
            new ReconciliationTotal("MOMO", 1L, new BigDecimal("180000.00")),
            new ReconciliationTotal("CASH", 1L, new BigDecimal("1850000.00")));

    @Mock private BranchRepository branches;
    @Mock private AccountRepository accounts;
    @Mock private CashClosingRepository closings;
    @Mock private PaymentTransactionRepository payments;
    @Mock private ReconciliationQueryRepository queries;
    @Mock private AccessScopeService access;
    @InjectMocks private SalesReconciliationServiceImpl service;

    @BeforeEach
    void allowBranch() {
        when(access.resolveBranchPermissions(ACTOR, BRANCH, PERMISSIONS)).thenReturn(Map.of(BRANCH, PERMISSIONS));
    }

    @Test
    void cashOpeningStaysInCashAndUnsettledMomoStaysInMomo() {
        var account = new Account();
        account.setFullName("Người kiểm thử");
        when(accounts.findById(ACTOR)).thenReturn(Optional.of(account));
        when(branches.findById(BRANCH)).thenReturn(Optional.of(new Branch()));
        when(queries.findTotals(BRANCH, DATE)).thenReturn(TOTALS);
        when(closings.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        String token = service.overview(ACTOR, BRANCH, DATE).basisToken();
        var saved = service.submit(ACTOR, BRANCH, DATE, new SubmitClosingRequest(token, null,
                new BigDecimal("500000.00"), Map.of(CASH, new BigDecimal("2330000.00"), MOMO, BigDecimal.ZERO),
                "Thiếu tiền mặt 20.000, MoMo đang chờ về tài khoản"));

        assertEquals("PENDING", saved.status());
        assertEquals(2, saved.channels().size());
        assertEquals(new BigDecimal("2350000.00"), saved.channels().get(0).expectedAmount());
        assertEquals(new BigDecimal("-20000.00"), saved.channels().get(0).difference());
        assertEquals(new BigDecimal("-180000.00"), saved.channels().get(1).difference());
        assertEquals("Người kiểm thử", saved.submittedBy());
        assertNotNull(saved.submittedAt());
    }

    @Test
    void rejectsMissingActualAndMissingVarianceReason() {
        when(queries.findTotals(BRANCH, DATE)).thenReturn(TOTALS);
        String token = service.overview(ACTOR, BRANCH, DATE).basisToken();
        var missingMomo = new SubmitClosingRequest(token, null, BigDecimal.ZERO, Map.of(CASH, BigDecimal.ZERO), "Ghi chú");
        var missingReason = new SubmitClosingRequest(token, null, BigDecimal.ZERO,
                Map.of(CASH, BigDecimal.ZERO, MOMO, BigDecimal.ZERO), "    ");

        assertEquals(ErrorCode.COM_003, assertThrows(BaseException.class,
                () -> service.submit(ACTOR, BRANCH, DATE, missingMomo)).getErrorCode());
        assertEquals(ErrorCode.COM_003, assertThrows(BaseException.class,
                () -> service.submit(ACTOR, BRANCH, DATE, missingReason)).getErrorCode());
        verify(closings, never()).saveAndFlush(any());
    }

    @Test
    void rejectsChangedTotalsBeforeApproving() {
        var closing = submittedClosing();
        when(closings.findByBranchIdAndBusinessDate(BRANCH, DATE)).thenReturn(Optional.of(closing));
        when(queries.findTotals(BRANCH, DATE)).thenReturn(TOTALS);

        assertEquals(ErrorCode.COM_006, assertThrows(BaseException.class,
                () -> service.approve(ACTOR, BRANCH, DATE, 0)).getErrorCode());
        verify(closings, never()).saveAndFlush(any());
    }

    @Test
    void approvesMatchingSnapshotAndRejectsFurtherChanges() {
        var closing = submittedClosing();
        when(closings.findByBranchIdAndBusinessDate(BRANCH, DATE)).thenReturn(Optional.of(closing));
        when(queries.findTotals(BRANCH, DATE)).thenReturn(List.of(new ReconciliationTotal("CASH", 1L, new BigDecimal("10.00"))));
        when(closings.saveAndFlush(any())).thenReturn(closing);
        var account = new Account();
        account.setUsername("reviewer");
        when(accounts.findById(ACTOR)).thenReturn(Optional.of(account));

        var approved = service.approve(ACTOR, BRANCH, DATE, 0);
        assertEquals("APPROVED", approved.status());
        assertEquals("reviewer", approved.approvedBy());
        assertNotNull(approved.approvedAt());
        assertEquals(ErrorCode.COM_006, assertThrows(BaseException.class,
                () -> service.approve(ACTOR, BRANCH, DATE, 0)).getErrorCode());
        verify(closings).saveAndFlush(any());
    }

    @Test
    void deniesApprovalWhenOnlyViewAndSubmitAreGranted() {
        when(access.resolveBranchPermissions(ACTOR, BRANCH, PERMISSIONS))
                .thenReturn(Map.of(BRANCH, List.of(RECONCILIATION_VIEW, RECONCILIATION_SUBMIT)));
        assertEquals(ErrorCode.AUTH_007, assertThrows(BaseException.class,
                () -> service.approve(ACTOR, BRANCH, DATE, 0)).getErrorCode());
        assertEquals(ErrorCode.AUTH_007, assertThrows(BaseException.class,
                () -> service.overview(ACTOR, "different-branch", DATE)).getErrorCode());
        verifyNoInteractions(closings, queries);
    }

    private CashClosing submittedClosing() {
        var closing = new CashClosing();
        closing.setId("closing-1");
        closing.setVersion(0L);
        closing.setStatus("PENDING");
        closing.setChannels(List.of(new CashClosing.Channel(ReconciliationChannel.CASH, 1,
                BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO)));
        return closing;
    }
}
