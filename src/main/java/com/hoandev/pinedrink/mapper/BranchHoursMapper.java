package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.BranchHours;
import com.hoandev.pinedrink.entity.dto.request.Branch.CreateBranchHoursRequest;
import com.hoandev.pinedrink.entity.dto.request.Branch.UpdateBranchHoursRequest;
import com.hoandev.pinedrink.entity.dto.response.Branch.BranchHoursResponse;
import org.springframework.stereotype.Component;

/** Ánh xạ lịch mở cửa của chi nhánh giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class BranchHoursMapper {

    /**
     * Ánh xạ dữ liệu lịch mở cửa của chi nhánh sang cấu trúc phản hồi của API.
     *
     * @param branchHours lịch mở cửa của chi nhánh
     * @return lịch mở cửa của chi nhánh sau khi xử lý
     */
    public BranchHoursResponse toResponse(BranchHours branchHours) {
        if (branchHours == null) {
            return null;
        }

        return BranchHoursResponse.builder()
                .id(branchHours.getId())
                .branchId(branchHours.getBranch().getId())
                .dayOfWeek(branchHours.getDayOfWeek())
                .openTime(branchHours.getOpenTime())
                .closeTime(branchHours.getCloseTime())
                .closed(branchHours.isClosed())
                .status(branchHours.getStatus())
                .createdAt(branchHours.getCreatedAt())
                .updatedAt(branchHours.getUpdatedAt())
                .build();
    }

    /**
     * Ánh xạ dữ liệu đầu vào để tạo bản ghi lịch mở cửa của chi nhánh.
     *
     * @param request dữ liệu để tạo lịch mở cửa của chi nhánh
     * @param branch chi nhánh
     * @return lịch mở cửa của chi nhánh sau khi xử lý
     */
    public BranchHours toEntity(CreateBranchHoursRequest request, Branch branch) {
        if (request == null) {
            return null;
        }

        BranchHours branchHours = new BranchHours();
        branchHours.setBranch(branch);
        branchHours.setDayOfWeek(request.getDayOfWeek());
        branchHours.setOpenTime(request.getOpenTime());
        branchHours.setCloseTime(request.getCloseTime());
        branchHours.setClosed(request.isClosed());
        return branchHours;
    }

    /**
     * Áp dụng dữ liệu thay đổi lên đối tượng lịch mở cửa của chi nhánh hiện có.
     *
     * @param branchHours lịch mở cửa của chi nhánh
     * @param request dữ liệu để cập nhật lịch mở cửa của chi nhánh
     */
    public void updateEntity(BranchHours branchHours, UpdateBranchHoursRequest request) {
        if (branchHours == null || request == null) {
            return;
        }

        if (request.getDayOfWeek() != null) {
            branchHours.setDayOfWeek(request.getDayOfWeek());
        }
        if (request.getOpenTime() != null) {
            branchHours.setOpenTime(request.getOpenTime());
        }
        if (request.getCloseTime() != null) {
            branchHours.setCloseTime(request.getCloseTime());
        }
        if (request.getClosed() != null) {
            branchHours.setClosed(request.getClosed());
        }
    }
}
