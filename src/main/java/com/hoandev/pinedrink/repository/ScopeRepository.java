package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.Scope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Truy vấn và lưu dữ liệu phạm vi phân quyền. */
@Repository
public interface ScopeRepository extends JpaRepository<Scope, String> {

    /**
     * Tìm phạm vi phân quyền theo phạm vi phân quyền loại, định danh chi nhánh.
     *
     * @param scopeType loại phạm vi phân quyền
     * @param branchId định danh chi nhánh
     * @return phạm vi phân quyền tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<Scope> findByScopeTypeAndBranchId(String scopeType, String branchId);

    /**
     * Tìm phạm vi phân quyền theo phạm vi phân quyền loại, định danh chi nhánh chưa có giá trị.
     *
     * @param scopeType loại phạm vi phân quyền
     * @return phạm vi phân quyền tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<Scope> findByScopeTypeAndBranchIdIsNull(String scopeType);
}
