package com.hoandev.pinedrink.utils;

import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;

/** Xóa cứng bản ghi; nếu còn khóa ngoại tham chiếu thì báo COM_006 (409) thay vì lỗi 500. */
public final class HardDelete {

    private HardDelete() {
    }

    /**
     * Xóa cứng và flush ngay để bắt vi phạm khóa ngoại.
     *
     * @param repository repository của entity
     * @param entity bản ghi cần xóa
     */
    public static <T> void execute(JpaRepository<T, String> repository, T entity) {
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BaseException(ErrorCode.COM_006);
        }
    }
}
