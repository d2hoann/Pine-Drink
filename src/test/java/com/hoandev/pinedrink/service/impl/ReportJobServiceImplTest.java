package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.configuration.RabbitMqProperties;
import com.hoandev.pinedrink.configuration.ReportStorageProperties;
import com.hoandev.pinedrink.entity.Account;
import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.ExportRequest;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.ReportJobMapper;
import com.hoandev.pinedrink.queue.publisher.EventPublisher;
import com.hoandev.pinedrink.repository.AccountRepository;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.ExportRequestRepository;
import com.hoandev.pinedrink.security.scope.AccessScopeContext;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.CategoryService;
import com.hoandev.pinedrink.service.ReportStorageService;
import com.hoandev.pinedrink.service.SalesDetailReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportJobServiceImplTest {
    @Mock private ExportRequestRepository exportRequestRepository;
    @Mock private AccountRepository accountRepository;
    @Mock private BranchRepository branchRepository;
    @Mock private EventPublisher eventPublisher;
    @Mock private RabbitMqProperties rabbitMqProperties;
    @Mock private ReportStorageProperties reportStorageProperties;
    @Mock private ReportStorageService reportStorageService;
    @Mock private CategoryService categoryService;
    @Mock private ReportJobMapper reportJobMapper;
    @Mock private SalesDetailReportService salesDetailReportService;
    @Mock private AccessScopeService accessScopeService;
    @InjectMocks private ReportJobServiceImpl service;

    @Test
    void downloadMetadataIsDeniedAfterBranchAccessIsRevoked() {
        Account owner = new Account();
        owner.setId("account-1");
        Branch branch = new Branch();
        branch.setId("branch-1");
        ExportRequest job = new ExportRequest();
        job.setRequestedBy(owner);
        job.setBranch(branch);

        when(exportRequestRepository.findById("job-1")).thenReturn(Optional.of(job));
        when(accessScopeService.resolveScopeByAccountId("account-1"))
                .thenReturn(new AccessScopeContext(false, Set.of("branch-2")));

        BaseException error = assertThrows(BaseException.class, () -> service.getJob("job-1", "account-1"));

        assertEquals(ErrorCode.AUTH_007, error.getErrorCode());
    }
}
