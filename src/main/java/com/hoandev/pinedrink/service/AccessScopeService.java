package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.Order;
import com.hoandev.pinedrink.entity.Scope;
import com.hoandev.pinedrink.security.scope.AccessScopeContext;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Giải quyết và thực thi quyền truy cập phạm vi tài khoản trên các dịch vụ nhận biết chi nhánh.
 */
public interface AccessScopeService {

    /**
     * Giải quyết quyền cấp phạm vi cho tài khoản hiện tại đã xác thực.
     *
     * @return phạm vi cho tài khoản hiện tại
     */
    AccessScopeContext resolveCurrentScope();
    /**
     * Giải quyết quyền cấp phạm vi cho một tài khoản cụ thể.
     *
     * @param accountId ID tài khoản cần giải quyết
     * @return phạm vi cho tài khoản mục tiêu
     */
    AccessScopeContext resolveScopeByAccountId(String accountId);

    /**
     * Lấy quyền theo từng chi nhánh từ các phân quyền còn hiệu lực.
     * Truyền branchId bằng null để lấy quyền trên tất cả chi nhánh.
     *
     * @param accountId định danh tài khoản
     * @param branchId định danh chi nhánh
     * @param permissionCodes các mã quyền cần phân giải
     * @return các mã quyền hiệu lực được nhóm theo định danh chi nhánh
     */
    Map<String, List<String>> resolveBranchPermissions(String accountId, String branchId, Collection<String> permissionCodes);
    /**
     * Đảm bảo tài khoản hiện tại có quyền truy cập cấp SYSTEM.
     */
    void assertSystemAccess();
    /**
     * Đảm bảo tài khoản hiện tại có thể xem hoặc sử dụng dữ liệu từ chi nhánh được chỉ định.
     *
     * @param branchId định danh chi nhánh
     */
    void assertCanAccessBranch(String branchId);
    /**
     * Đảm bảo tài khoản hiện tại có thể xem đơn hàng được chỉ định.
     *
     * @param order đơn hàng được kiểm tra
     */
    void assertCanViewOrder(Order order);
    /**
     * Đảm bảo tài khoản được chỉ định có thể xem đơn hàng.
     *
     * @param order đơn hàng được kiểm tra
     * @param accountId định danh tài khoản cần kiểm tra
     */
    void assertCanViewOrder(Order order, String accountId);
    /**
     * Đảm bảo tài khoản hiện tại có thể quản lý (tạo/cập nhật/xóa) dữ liệu trong chi nhánh được chỉ định.
     *
     * @param branchId định danh chi nhánh
     */
    void assertCanManageBranch(String branchId);
    /**
     * Đảm bảo tài khoản hiện tại có thể quản lý dữ liệu trong chi nhánh được chỉ định.
     *
     * @param branchId định danh chi nhánh
     */
    void assertCanDeleteBranch(String branchId);
    /**
     * Đảm bảo tài khoản hiện tại có thể xóa hoặc vô hiệu hóa chi nhánh được chỉ định.
     *
     * @param targetAccountId định danh tài khoản đích
     */
    void assertCanAccessAccount(String targetAccountId);
    /**
     * Đảm bảo tài khoản hiện tại có thể truy cập tài khoản mục tiêu.
     *
     * @param scope phạm vi quyền cần kiểm tra
     */
    void assertCanAccessScope(Scope scope);
    /**
     * Đảm bảo tài khoản hiện tại có thể truy cập phạm vi mục tiêu.
     *
     * @param scopeType loại phạm vi quyền đích
     * @param branchId định danh chi nhánh
     */
    void assertCanManageTargetScope(String scopeType, String branchId);
}
