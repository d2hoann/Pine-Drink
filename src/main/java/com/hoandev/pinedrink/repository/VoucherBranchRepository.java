package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.VoucherBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/** Truy vấn và lưu dữ liệu chi nhánh áp dụng mã ưu đãi. */
@Repository
public interface VoucherBranchRepository extends JpaRepository<VoucherBranch, String> {
    /**
     * Finds voucher branches by a collection of voucher IDs.
     *
     * @param voucherIds the collection of voucher IDs
     * @return the list of voucher branches
     */
    List<VoucherBranch> findByVoucherIdIn(Collection<String> voucherIds);

    /**
     * Kiểm tra sự tồn tại của chi nhánh áp dụng mã ưu đãi theo định danh mã ưu đãi.
     *
     * @param voucherId định danh mã ưu đãi
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByVoucherId(String voucherId);

    /**
     * Kiểm tra sự tồn tại của chi nhánh áp dụng mã ưu đãi theo định danh mã ưu đãi, định danh chi nhánh.
     *
     * @param voucherId định danh mã ưu đãi
     * @param branchId định danh chi nhánh
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByVoucherIdAndBranchId(String voucherId, String branchId);

    /**
     * Deletes voucher branches by voucher ID.
     *
     * @param voucherId the ID of the voucher
     */
    void deleteByVoucherId(String voucherId);
}
