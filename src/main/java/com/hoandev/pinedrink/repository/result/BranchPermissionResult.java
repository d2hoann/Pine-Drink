package com.hoandev.pinedrink.repository.result;

/** Dữ liệu quyền trong phạm vi chi nhánh được ánh xạ trực tiếp từ truy vấn. */
public interface BranchPermissionResult {

    /**
     * Trả về định danh chi nhánh.
     *
     * @return định danh chi nhánh
     */
    String getBranchId();

    /**
     * Trả về mã quyền.
     *
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    String getPermissionCode();
}
