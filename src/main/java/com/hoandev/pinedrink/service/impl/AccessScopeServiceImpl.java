package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.AccountRoleAssignment;
import com.hoandev.pinedrink.entity.CustomerProfile;
import com.hoandev.pinedrink.entity.Order;
import com.hoandev.pinedrink.entity.Scope;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.repository.AccountRoleAssignmentRepository;
import com.hoandev.pinedrink.repository.CustomerProfileRepository;
import com.hoandev.pinedrink.repository.RolePermissionRepository;
import com.hoandev.pinedrink.repository.result.BranchPermissionResult;
import com.hoandev.pinedrink.security.UserPrincipal;
import com.hoandev.pinedrink.security.scope.AccessScopeContext;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.utils.Constants;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Triển khai {@link AccessScopeService}.
 */
@Service
public class AccessScopeServiceImpl implements AccessScopeService {

    private final AccountRoleAssignmentRepository assignmentRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final RolePermissionRepository rolePermissionRepository;

    /**
     * Khởi tạo thành phần xử lý phạm vi truy cập với các phụ thuộc cần dùng.
     *
     * @param assignmentRepository repository truy cập gán vai trò cho tài khoản
     * @param customerProfileRepository repository truy cập hồ sơ khách hàng
     * @param rolePermissionRepository repository truy cập quyền được cấp cho vai trò
     */
    public AccessScopeServiceImpl(
            AccountRoleAssignmentRepository assignmentRepository,
            CustomerProfileRepository customerProfileRepository,
            RolePermissionRepository rolePermissionRepository) {
        this.assignmentRepository = assignmentRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.rolePermissionRepository = rolePermissionRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public AccessScopeContext resolveCurrentScope() {
        return resolveScopeByAccountId(getCurrentPrincipal().getId());
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public AccessScopeContext resolveScopeByAccountId(String accountId) {
        return resolveAccessScope(accountId);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public Map<String, List<String>> resolveBranchPermissions(
            String accountId, String branchId, Collection<String> permissionCodes) {
        if (permissionCodes.isEmpty()) {
            return Map.of();
        }
        return rolePermissionRepository.findActiveBranchPermissions(accountId, branchId, permissionCodes, LocalDateTime.now())
                .stream()
                .collect(Collectors.groupingBy(BranchPermissionResult::getBranchId,
                        Collectors.mapping(BranchPermissionResult::getPermissionCode, Collectors.toList())));
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public void assertSystemAccess() {
        if (resolveCurrentScope().fullAccess()) {
            return;
        }
        throw new BaseException(ErrorCode.AUTH_007);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public void assertCanAccessBranch(String branchId) {
        AccessScopeContext scope = resolveCurrentScope();
        if (scope.fullAccess() || scope.branchIds().contains(branchId)) {
            return;
        }
        throw new BaseException(ErrorCode.AUTH_007);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true, noRollbackFor = BaseException.class)
    public void assertCanViewOrder(Order order) {
        assertCanViewOrder(order, getCurrentPrincipal().getId());
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true, noRollbackFor = BaseException.class)
    public void assertCanViewOrder(Order order, String accountId) {
        AccessScopeContext scope = resolveScopeByAccountId(accountId);

        if (scope.fullAccess()) {
            return;
        }

        if (order.getBranch() != null
                && order.getBranch().getId() != null
                && scope.branchIds().contains(order.getBranch().getId())) {
            return;
        }

        if (isOwnOrder(order, accountId)) {
            return;
        }

        throw new BaseException(ErrorCode.AUTH_007);
    }
    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public void assertCanManageBranch(String branchId) {
        assertCanAccessBranch(branchId);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public void assertCanDeleteBranch(String branchId) {
        assertCanAccessBranch(branchId);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public void assertCanAccessAccount(String targetAccountId) {
        AccessScopeContext accessScope = resolveCurrentScope();
        if (accessScope.fullAccess()) {
            return;
        }
        if (hasSharedBranchScope(targetAccountId, accessScope.branchIds())) {
            return;
        }
        throw new BaseException(ErrorCode.AUTH_007);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public void assertCanAccessScope(Scope scope) {
        AccessScopeContext accessScope = resolveCurrentScope();
        if (accessScope.fullAccess()) {
            return;
        }
        if (scope.getBranch() == null || !accessScope.branchIds().contains(scope.getBranch().getId())) {
            throw new BaseException(ErrorCode.AUTH_007);
        }
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public void assertCanManageTargetScope(String scopeType, String branchId) {
        AccessScopeContext accessScope = resolveCurrentScope();
        if (accessScope.fullAccess()) {
            return;
        }
        if (!Constants.SCOPE_BRANCH.equals(normalizeScopeType(scopeType))) {
            throw new BaseException(ErrorCode.AUTH_007);
        }
        String normalizedBranchId = normalizeNullable(branchId);
        if (normalizedBranchId == null || !accessScope.branchIds().contains(normalizedBranchId)) {
            throw new BaseException(ErrorCode.AUTH_007);
        }
    }

    /**
     * Kiểm tra xem tài khoản mục tiêu có ít nhất một phạm vi BRANCH đang hoạt động chung với người gọi không.
     *
     * @param targetAccountId tài khoản đang được truy cập
     * @param allowedBranchIds các ID chi nhánh được cấp cho người gọi hiện tại
     * @return true khi tài khoản mục tiêu thuộc một trong các chi nhánh được phép
     */
    private boolean hasSharedBranchScope(String targetAccountId, Set<String> allowedBranchIds) {
        if (allowedBranchIds.isEmpty()) {
            return false;
        }
        return assignmentRepository.findActiveAssignmentsByAccountId(targetAccountId, LocalDateTime.now()).stream()
                .map(AccountRoleAssignment::getScope)
                .filter(scope -> Constants.SCOPE_BRANCH.equals(scope.getScopeType()))
                .filter(scope -> scope.getBranch() != null)
                .map(scope -> scope.getBranch().getId())
                .anyMatch(allowedBranchIds::contains);
    }

    /**
     * Kiểm tra điều kiện Own đơn hàng.
     *
     * @param order đơn hàng
     * @param accountId định danh tài khoản
     * @return {@code true} nếu điều kiện kiểm tra được đáp ứng
     */
    private boolean isOwnOrder(Order order, String accountId) {
        return customerProfileRepository.findByAccountId(accountId)
                .map(CustomerProfile::getId)
                .filter(customerId -> order.getCustomer() != null && customerId.equals(order.getCustomer().getId()))
                .isPresent();
    }

    /**
     * Xác định phạm vi truy cập từ dữ liệu hiện có.
     *
     * @param accountId định danh tài khoản
     * @return ngữ cảnh phân quyền sau khi xử lý
     */
    private AccessScopeContext resolveAccessScope(String accountId) {
        // Khách hàng được gán phạm vi SYSTEM khi đăng ký nhưng không có quyền nhân sự ở chi nhánh nào.
        List<AccountRoleAssignment> assignments = assignmentRepository
                .findActiveAssignmentsByAccountId(accountId, LocalDateTime.now()).stream()
                .filter(assignment -> !Constants.ROLE_CUSTOMER.equals(assignment.getRole().getCode()))
                .toList();

        boolean fullAccess = assignments.stream().anyMatch(assignment ->
                Constants.SCOPE_SYSTEM.equals(assignment.getScope().getScopeType())
        );
        if (fullAccess) {
            return new AccessScopeContext(true, Set.of());
        }

        Set<String> branchIds = new HashSet<>();
        for (AccountRoleAssignment assignment : assignments) {
            Scope scope = assignment.getScope();
            if (scope.getBranch() != null && scope.getBranch().getId() != null) {
                branchIds.add(scope.getBranch().getId());
            }
        }
        return new AccessScopeContext(false, branchIds);
    }

    /**
     * Lấy Current Principal.
     *
     * @return danh tính và quyền của người dùng sau khi xử lý
     */
    private UserPrincipal getCurrentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new BaseException(ErrorCode.AUTH_003);
        }
        return principal;
    }

    /**
     * Chuẩn hóa phạm vi phân quyền loại trước khi sử dụng.
     *
     * @param scopeType loại phạm vi phân quyền
     * @return phạm vi phân quyền loại trước khi sử dụng
     */
    private String normalizeScopeType(String scopeType) {
        String normalized = normalizeNullable(scopeType);
        if (normalized == null) {
            return Constants.SCOPE_SYSTEM;
        }
        String upper = normalized.toUpperCase();
        if (!Constants.SCOPE_SYSTEM.equals(upper) && !Constants.SCOPE_BRANCH.equals(upper)) {
            throw new BaseException(ErrorCode.COM_004, "Unsupported scope type: " + scopeType);
        }
        return upper;
    }

    /**
     * Chuẩn hóa giá trị có thể để trống trước khi sử dụng.
     *
     * @param value giá trị
     * @return giá trị có thể để trống trước khi sử dụng
     */
    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
