package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.request.Account.AdminResetPasswordRequest;
import com.hoandev.pinedrink.entity.dto.request.Account.AssignRoleRequest;
import com.hoandev.pinedrink.entity.dto.request.Account.CreateAccountRequest;
import com.hoandev.pinedrink.entity.dto.request.Account.UpdateAccountRequest;
import com.hoandev.pinedrink.entity.dto.request.Account.UpdateAccountStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.Account.AccountDetailResponse;
import com.hoandev.pinedrink.entity.dto.response.Account.AccountListItemResponse;
import com.hoandev.pinedrink.entity.dto.response.Account.AccountRoleAssignmentResponse;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Định nghĩa các thao tác nghiệp vụ tài khoản. */
public interface AccountService {

    /**
     * Tìm và phân trang tài khoản theo bộ lọc quản trị.
     *
     * @param keyword từ khóa tìm kiếm
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param roleCode mã vai trò
     * @param branchId định danh chi nhánh
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu tài khoản cùng thông tin phân trang
     */
    PageResponse<AccountListItemResponse> searchAccounts(String keyword,
                                                         String status,
                                                         String roleCode,
                                                         String branchId,
                                                         Pageable pageable);

    /**
     * Lấy tài khoản Detail.
     *
     * @param id định danh tài khoản
     * @return tài khoản Detail
     */
    AccountDetailResponse getAccountDetail(String id);

    /**
     * Tạo tài khoản.
     *
     * @param request dữ liệu để tạo tài khoản
     * @return tài khoản
     */
    AccountDetailResponse createAccount(CreateAccountRequest request);

    /**
     * Cập nhật tài khoản.
     *
     * @param id định danh tài khoản
     * @param request dữ liệu để cập nhật tài khoản
     * @return dữ liệu tài khoản được trả cho bên gọi
     */
    AccountDetailResponse updateAccount(String id, UpdateAccountRequest request);

    /**
     * Cập nhật trạng thái tài khoản.
     *
     * @param id định danh tài khoản
     * @param request dữ liệu để cập nhật trạng thái tài khoản
     * @return dữ liệu tài khoản được trả cho bên gọi
     */
    AccountDetailResponse updateAccountStatus(String id, UpdateAccountStatusRequest request);

    /**
     * Đặt lại mật khẩu tài khoản từ chức năng dành cho quản trị viên.
     *
     * @param id định danh tài khoản
     * @param request dữ liệu để đặt lại mật khẩu
     */
    void adminResetPassword(String id, AdminResetPasswordRequest request);

    /**
     * Lấy tài khoản Roles.
     *
     * @param id định danh gán vai trò cho tài khoản
     * @return danh sách gán vai trò cho tài khoản thỏa các điều kiện yêu cầu
     */
    List<AccountRoleAssignmentResponse> getAccountRoles(String id);

    /**
     * Gán vai trò cho tài khoản theo phạm vi yêu cầu.
     *
     * @param id định danh gán vai trò cho tài khoản
     * @param request dữ liệu để gán vai trò
     * @return danh sách gán vai trò cho tài khoản thỏa các điều kiện yêu cầu
     */
    List<AccountRoleAssignmentResponse> assignRole(String id, AssignRoleRequest request);

    /**
     * Thu hồi quyền gán vai trò đã chọn của tài khoản.
     *
     * @param id định danh tài khoản
     * @param assignmentId định danh bản ghi gán vai trò
     */
    void revokeRole(String id, String assignmentId);
}
