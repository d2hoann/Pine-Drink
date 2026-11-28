package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.ExportRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu yêu cầu xuất báo cáo. */
@Repository
public interface ExportRequestRepository extends JpaRepository<ExportRequest, String> {

    /**
     * Tìm yêu cầu xuất báo cáo theo định danh bản ghi With người yêu cầu.
     *
     * @param id định danh yêu cầu xuất báo cáo
     * @return yêu cầu xuất báo cáo tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Query("""
            SELECT e
            FROM ExportRequest e
            LEFT JOIN FETCH e.requestedBy
            LEFT JOIN FETCH e.branch
            WHERE e.id = :id
            """)
    Optional<ExportRequest> findByIdWithRequestedBy(@Param("id") String id);

    /**
     * Tìm yêu cầu xuất báo cáo theo định danh người yêu cầu, thời điểm tạo trong khoảng yêu cầu.
     *
     * @param requestedById định danh tài khoản yêu cầu báo cáo
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu yêu cầu xuất báo cáo cùng thông tin phân trang
     */
    @Query("""
            SELECT e
            FROM ExportRequest e
            WHERE e.requestedBy.id = :requestedById
              AND (:fromDate IS NULL OR e.createdAt >= :fromDate)
              AND (:toDate IS NULL OR e.createdAt < :toDate)
            """)
    Page<ExportRequest> findByRequestedByIdAndCreatedAtRange(
            @Param("requestedById") String requestedById,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable);

    /**
     * Đếm yêu cầu xuất báo cáo theo định danh người yêu cầu.
     *
     * @param requestedById định danh tài khoản yêu cầu báo cáo
     * @return số bản ghi thỏa điều kiện
     */
    @Query("""
            SELECT COUNT(e)
            FROM ExportRequest e
            WHERE e.requestedBy.id = :requestedById
            """)
    long countByRequestedById(@Param("requestedById") String requestedById);

    /**
     * Đếm yêu cầu xuất báo cáo theo trạng thái.
     *
     * @param requestedById định danh tài khoản yêu cầu báo cáo
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return số bản ghi thỏa điều kiện
     */
    @Query("""
            SELECT COUNT(e)
            FROM ExportRequest e
            WHERE e.requestedBy.id = :requestedById
              AND e.status = :status
            """)
    long countByStatus(@Param("requestedById") String requestedById,
                       @Param("status") String status);

    /**
     * Đếm yêu cầu xuất báo cáo theo trạng thái.
     *
     * @param requestedById định danh tài khoản yêu cầu báo cáo
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param startedAt thời điểm bắt đầu xử lý
     * @return số bản ghi thỏa điều kiện
     */
    @Query("""
            SELECT COUNT(e)
            FROM ExportRequest e
            WHERE e.requestedBy.id = :requestedById
              AND e.status = :status
              AND e.startedAt < :startedAt
            """)
    long countStaleByStatus(@Param("requestedById") String requestedById,
                            @Param("status") String status,
                            @Param("startedAt") LocalDateTime startedAt);
}
