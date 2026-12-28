package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.dto.request.Report.ProductReportRequest;
import java.util.Optional;

/**
 * Service chịu trách nhiệm thực thi các job xuất báo cáo.
 * <p>
 * Service này chứa luồng nghiệp vụ để tải yêu cầu xuất báo cáo, sinh file,
 * lưu file và cập nhật trạng thái job. Service được tách độc lập khỏi
 * RabbitMQ để tầng nhắn tin chỉ đóng vai trò adapter vận chuyển thông điệp.
 */
public interface ReportExportService {

    /**
     * Thực thi một job xuất báo cáo đang ở trạng thái chờ xử lý.
     * <p>
     * Implementation nên có tính idempotent với các job không còn ở trạng thái
     * {@code PENDING}: nếu job không tồn tại hoặc đã chuyển sang trạng thái khác,
     * lời gọi nên kết thúc mà không sinh thêm file mới.
     *
     * @param jobId mã định danh của job xuất báo cáo
     */
    void export(String jobId);

    /**
     * Xuất báo cáo sản phẩm ngay khi số dòng dưới ngưỡng chạy nền.
     *
     * @param request bộ lọc báo cáo
     * @return tệp PDF, hoặc rỗng khi cần chuyển sang chạy nền
     */
    Optional<GeneratedReportFile> exportProductCatalogIfSmall(ProductReportRequest request);
}
