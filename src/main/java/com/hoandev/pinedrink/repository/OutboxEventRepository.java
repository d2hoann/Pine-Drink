package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu sự kiện lưu chờ phát. */
@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, String> {
    /**
     * Tìm sự kiện lưu chờ phát theo trạng thái và sắp xếp theo thời điểm tạo.
     *
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return danh sách sự kiện lưu chờ phát thỏa các điều kiện yêu cầu
     */
    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(String status);
}
