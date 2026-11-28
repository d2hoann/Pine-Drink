package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.BranchHours;
import com.hoandev.pinedrink.entity.dto.request.Branch.CreateBranchHoursRequest;
import com.hoandev.pinedrink.entity.dto.request.Branch.UpdateBranchHoursRequest;
import com.hoandev.pinedrink.entity.dto.response.Branch.BranchHoursResponse;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.BranchHoursMapper;
import com.hoandev.pinedrink.repository.BranchHoursRepository;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.BranchHoursService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/** Triển khai nghiệp vụ lịch mở cửa của chi nhánh theo hợp đồng của dịch vụ. */
@Service
@Slf4j
public class BranchHoursServiceImpl implements BranchHoursService {
    private final BranchHoursRepository branchHoursRepository;
    private final BranchRepository branchRepository;
    private final BranchHoursMapper branchHoursMapper;
    private final AccessScopeService accessScopeService;

    /**
     * Khởi tạo thành phần xử lý lịch mở cửa của chi nhánh với các phụ thuộc cần dùng.
     *
     * @param branchHoursRepository repository truy cập lịch mở cửa của chi nhánh
     * @param branchRepository repository truy cập chi nhánh
     * @param branchHoursMapper bộ ánh xạ dữ liệu lịch mở cửa của chi nhánh
     * @param accessScopeService dịch vụ phạm vi truy cập được sử dụng
     */
    public BranchHoursServiceImpl(BranchHoursRepository branchHoursRepository, BranchRepository branchRepository, BranchHoursMapper branchHoursMapper, AccessScopeService accessScopeService) {
        this.branchHoursRepository = branchHoursRepository;
        this.branchRepository = branchRepository;
        this.branchHoursMapper = branchHoursMapper;
        this.accessScopeService = accessScopeService;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public BranchHoursResponse create(String branchId, CreateBranchHoursRequest request) {
        accessScopeService.assertCanManageBranch(branchId);
        validateTimeRange(request.getOpenTime(), request.getCloseTime());
        if (branchHoursRepository.existsByBranchIdAndDayOfWeek(branchId, request.getDayOfWeek())) {
            throw new BaseException(ErrorCode.BRANCH_006);
        }
        Branch branch = getBranchOrThrow(branchId);
        BranchHours branchHours = branchHoursMapper.toEntity(request, branch);
        branchHours = branchHoursRepository.save(branchHours);
        log.info("Branch hours created: id={}, branchId={}, dayOfWeek={}", branchHours.getId(), branchId, branchHours.getDayOfWeek());
        return branchHoursMapper.toResponse(branchHours);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public BranchHoursResponse update(String branchId, String id, UpdateBranchHoursRequest request) {
        accessScopeService.assertCanManageBranch(branchId);
        BranchHours branchHours = getBranchHoursOrThrow(branchId, id);
        int nextDayOfWeek = request.getDayOfWeek() == null ? branchHours.getDayOfWeek() : request.getDayOfWeek();
        if (branchHoursRepository.existsByBranchIdAndDayOfWeekAndIdNot(branchId, nextDayOfWeek, id)) {
            throw new BaseException(ErrorCode.BRANCH_006);
        }
        branchHoursMapper.updateEntity(branchHours, request);
        validateTimeRange(branchHours.getOpenTime(), branchHours.getCloseTime());
        branchHours = branchHoursRepository.save(branchHours);
        log.info("Branch hours updated: id={}, branchId={}, dayOfWeek={}", branchHours.getId(), branchId, branchHours.getDayOfWeek());
        return branchHoursMapper.toResponse(branchHours);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public void delete(String branchId, String id) {
        accessScopeService.assertCanManageBranch(branchId);
        BranchHours branchHours = getBranchHoursOrThrow(branchId, id);
        branchHoursRepository.delete(branchHours);
        log.info("Branch hours deleted: id={}, branchId={}", id, branchId);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public BranchHoursResponse getById(String branchId, String id) {
        return branchHoursMapper.toResponse(getBranchHoursOrThrow(branchId, id));
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public List<BranchHoursResponse> getByBranch(String branchId) {
        getBranchOrThrow(branchId);
        return branchHoursRepository.findByBranchId(branchId).stream()
                .sorted(Comparator.comparingInt(BranchHours::getDayOfWeek))
                .map(branchHoursMapper::toResponse)
                .toList();
    }

    /**
     * Lấy chi nhánh hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param branchId định danh chi nhánh
     * @return chi nhánh sau khi xử lý
     */
    private Branch getBranchOrThrow(String branchId) {
        return branchRepository.findById(branchId).orElseThrow(() -> new BaseException(ErrorCode.BRANCH_001));
    }

    /**
     * Lấy lịch mở cửa của chi nhánh hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param branchId định danh chi nhánh
     * @param id định danh lịch mở cửa của chi nhánh
     * @return lịch mở cửa của chi nhánh sau khi xử lý
     */
    private BranchHours getBranchHoursOrThrow(String branchId, String id) {
        return branchHoursRepository.findByIdAndBranchId(id, branchId)
                .orElseThrow(() -> new BaseException(ErrorCode.BRANCH_005));
    }

    /**
     * Kiểm tra tính hợp lệ của giờ Range.
     *
     * @param openTime giờ mở cửa
     * @param closeTime giờ đóng cửa
     */
    private void validateTimeRange(LocalTime openTime, LocalTime closeTime) {
        if (openTime == null || closeTime == null || !openTime.isBefore(closeTime)) {
            throw new BaseException(ErrorCode.BRANCH_007);
        }
    }
}
