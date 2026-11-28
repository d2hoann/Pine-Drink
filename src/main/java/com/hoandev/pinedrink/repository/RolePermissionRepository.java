package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.RolePermission;
import com.hoandev.pinedrink.repository.result.BranchPermissionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/** Truy vấn và lưu dữ liệu quyền được cấp cho vai trò. */
@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, String> {
    /**
     * Finds all role permissions for the specified role ID.
     *
     * @param roleId the ID of the role
     * @return a list of role permissions for the specified role ID
     */
    List<RolePermission> findByRoleId(String roleId);

    /**
     * Tìm quyền được cấp cho vai trò theo định danh tài khoản.
     *
     * @param accountId định danh tài khoản
     * @param now thời điểm hiện tại dùng để đối chiếu
     * @return danh sách quyền được cấp cho vai trò thỏa các điều kiện yêu cầu
     */
    @Query("""
            select distinct p.code
            from AccountRoleAssignment ara
            join ara.role r
            join RolePermission rp on rp.role.id = r.id
            join rp.permission p
            where ara.account.id = :accountId
              and ara.status = 'ACTIVE'
              and (ara.expiresAt is null or ara.expiresAt > :now)
              and rp.status = 'ACTIVE'
              and p.status = 'ACTIVE'
            order by p.code asc
            """)
    List<String> findActivePermissionCodesByAccountId(String accountId, LocalDateTime now);

    /**
     * Tìm đang hoạt động chi nhánh Permissions.
     *
     * @param accountId định danh tài khoản
     * @param branchId định danh chi nhánh
     * @param permissionCodes các mã quyền cần đối chiếu
     * @param now thời điểm hiện tại dùng để đối chiếu
     * @return danh sách quyền được cấp cho vai trò thỏa các điều kiện yêu cầu
     */
    @Query("""
            select distinct branch.id as branchId, permission.code as permissionCode
            from Branch branch, AccountRoleAssignment assignment
            join assignment.scope scope
            join assignment.role role
            join RolePermission rolePermission on rolePermission.role = role
            join rolePermission.permission permission
            where assignment.account.id = :accountId
              and assignment.status = 'ACTIVE'
              and (assignment.expiresAt is null or assignment.expiresAt > :now)
              and scope.status = 'ACTIVE'
              and (scope.scopeType = 'SYSTEM' or scope.branch.id = branch.id)
              and role.status = 'ACTIVE'
              and rolePermission.status = 'ACTIVE' and permission.status = 'ACTIVE'
              and permission.code in :permissionCodes
              and (:branchId is null or branch.id = :branchId)
            order by branch.id, permission.code
            """)
    List<BranchPermissionResult> findActiveBranchPermissions(
            String accountId, String branchId, Collection<String> permissionCodes, LocalDateTime now);

    /**
     * Tìm đang hoạt động Matrix Entries.
     *
     * @return danh sách quyền được cấp cho vai trò thỏa các điều kiện yêu cầu
     */
    @Query("""
            select rp
            from RolePermission rp
            join fetch rp.role r
            join fetch rp.permission p
            where rp.status = 'ACTIVE'
              and r.status = 'ACTIVE'
              and p.status = 'ACTIVE'
            order by r.code asc, p.code asc
            """)
    List<RolePermission> findActiveMatrixEntries();
}
