package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for managing {@link Account} entities.
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, String>, JpaSpecificationExecutor<Account> {

    /**
     * Finds an account by its unique username.
     *
     * @param username the username to search for
     * @return an {@link Optional} containing the account if found
     */
    Optional<Account> findByUsername(String username);

    /**
     * Finds an account by its unique email address.
     *
     * @param email the email to search for
     * @return an {@link Optional} containing the account if found
     */
    Optional<Account> findByEmail(String email);

    /**
     * Tìm tài khoản theo nhà cung cấp xác thực, định danh nhà cung cấp.
     *
     * @param authProvider nhà cung cấp xác thực
     * @param providerId định danh nhà cung cấp
     * @return tài khoản tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<Account> findByAuthProviderAndProviderId(String authProvider, String providerId);

    /**
     * Checks whether an account with the given username already exists.
     *
     * @param username the username to check
     * @return true if an account with the username exists
     */
    boolean existsByUsername(String username);

    /**
     * Checks whether an account with the given email already exists.
     *
     * @param email the email to check
     * @return true if an account with the email exists
     */
    boolean existsByEmail(String email);

    /**
     * Checks whether an account with the given phone number already exists.
     *
     * @param phone the phone number to check
     * @return true if an account with the phone number exists
     */
    boolean existsByPhone(String phone);

    /**
     * Checks whether an account with the given phone number exists,
     * excluding the account with the specified ID.
     *
     * @param phone the phone number to check
     * @param id the account ID to exclude from the check
     * @return true if another account with the phone number exists
     */
    boolean existsByPhoneAndIdNot(String phone, String id);

    /**
     * Checks whether an account with the given email exists,
     * excluding the account with the specified ID.
     *
     * @param email the email to check
     * @param id the account ID to exclude from the check
     * @return true if another account with the email exists
     */
    boolean existsByEmailAndIdNot(String email, String id);

    /**
     * Tìm tài khoản theo chi nhánh.
     *
     * @param branchId định danh chi nhánh
     * @param accountId định danh tài khoản
     * @param now thời điểm hiện tại dùng để đối chiếu
     * @return danh sách tài khoản thỏa các điều kiện yêu cầu
     */
    @Query("""
            select distinct account
            from AccountRoleAssignment assignment
            join assignment.account account
            join assignment.role role
            join assignment.scope scope
            where account.status = 'ACTIVE'
              and (:accountId is null or account.id = :accountId)
              and assignment.status = 'ACTIVE'
              and (assignment.expiresAt is null or assignment.expiresAt > :now)
              and role.status = 'ACTIVE' and role.code <> 'CUSTOMER'
              and scope.status = 'ACTIVE' and scope.branch.id = :branchId
            order by account.fullName, account.id
            """)
    List<Account> findActiveStaffByBranch(String branchId, String accountId, LocalDateTime now);

    /**
     * Kiểm tra ảnh đại diện có đang được tài khoản khác sử dụng.
     *
     * @param avatarUrl đường dẫn ảnh đại diện
     * @param id định danh tài khoản được bỏ qua
     * @return {@code true} nếu có tài khoản khác dùng ảnh này
     */
    boolean existsByAvatarUrlAndIdNot(String avatarUrl, String id);
}
