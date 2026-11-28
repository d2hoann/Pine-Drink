package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.Voucher;
import com.hoandev.pinedrink.entity.VoucherBranch;
import com.hoandev.pinedrink.entity.dto.request.Voucher.CreateVoucherRequest;
import com.hoandev.pinedrink.entity.dto.request.Voucher.UpdateVoucherRequest;
import com.hoandev.pinedrink.entity.dto.request.Voucher.UpdateVoucherStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Voucher.VoucherResponse;
import com.hoandev.pinedrink.entity.dto.response.Voucher.VoucherSummaryResponse;
import com.hoandev.pinedrink.entity.enums.DiscountType;
import com.hoandev.pinedrink.entity.enums.EntityStatus;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.VoucherMapper;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.VoucherBranchRepository;
import com.hoandev.pinedrink.repository.VoucherRepository;
import com.hoandev.pinedrink.repository.VoucherUsageRepository;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.VoucherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** Triển khai nghiệp vụ mã ưu đãi theo hợp đồng của dịch vụ. */
@Service
@Slf4j
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;
    private final VoucherBranchRepository voucherBranchRepository;
    private final VoucherUsageRepository voucherUsageRepository;
    private final BranchRepository branchRepository;
    private final VoucherMapper voucherMapper;
    private final AccessScopeService accessScopeService;

    /**
     * Khởi tạo thành phần xử lý mã ưu đãi với các phụ thuộc cần dùng.
     *
     * @param voucherRepository repository truy cập mã ưu đãi
     * @param voucherBranchRepository repository truy cập chi nhánh áp dụng mã ưu đãi
     * @param voucherUsageRepository repository truy cập lượt sử dụng mã ưu đãi
     * @param branchRepository repository truy cập chi nhánh
     * @param voucherMapper bộ ánh xạ dữ liệu mã ưu đãi
     * @param accessScopeService dịch vụ phạm vi truy cập được sử dụng
     */
    public VoucherServiceImpl(VoucherRepository voucherRepository, VoucherBranchRepository voucherBranchRepository, VoucherUsageRepository voucherUsageRepository, BranchRepository branchRepository, VoucherMapper voucherMapper, AccessScopeService accessScopeService) {
        this.voucherRepository = voucherRepository;
        this.voucherBranchRepository = voucherBranchRepository;
        this.voucherUsageRepository = voucherUsageRepository;
        this.branchRepository = branchRepository;
        this.voucherMapper = voucherMapper;
        this.accessScopeService = accessScopeService;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public VoucherResponse create(CreateVoucherRequest request) {
        accessScopeService.assertSystemAccess();
        String normalizedCode = normalizeCode(request.getCode());
        validateVoucherRules(request.getDiscountType(), request.getDiscountValue(), request.getMaxDiscountAmount(),
                request.getMinOrderAmount(), request.getUsageLimit(), request.getUsageLimitPerCustomer(),
                request.getStartAt(), request.getEndAt());
        if (voucherRepository.existsByCode(normalizedCode)) {
            throw new BaseException(ErrorCode.VOUCHER_002);
        }

        List<String> branchIds = normalizeBranchIds(request.getBranchIds());
        List<Branch> branches = resolveBranches(branchIds);

        Voucher voucher = voucherMapper.toEntity(request, normalizedCode);
        voucher.setStatus(EntityStatus.ACTIVE.getValue());
        voucher = voucherRepository.save(voucher);
        replaceBranchScope(voucher, branches);
        log.info("Voucher created: id={}, code={}", voucher.getId(), voucher.getCode());
        return voucherMapper.toResponse(voucher, branchIds);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public VoucherResponse update(String id, UpdateVoucherRequest request) {
        accessScopeService.assertSystemAccess();
        Voucher voucher = getVoucherOrThrow(id);
        String normalizedCode = normalizeCode(request.getCode());
        validateVoucherRules(request.getDiscountType(), request.getDiscountValue(), request.getMaxDiscountAmount(),
                request.getMinOrderAmount(), request.getUsageLimit(), request.getUsageLimitPerCustomer(),
                request.getStartAt(), request.getEndAt());
        if (voucherRepository.existsByCodeAndIdNot(normalizedCode, id)) {
            throw new BaseException(ErrorCode.VOUCHER_002);
        }

        List<String> branchIds = normalizeBranchIds(request.getBranchIds());
        List<Branch> branches = resolveBranches(branchIds);

        voucherMapper.updateEntity(voucher, request, normalizedCode);
        voucher = voucherRepository.save(voucher);
        replaceBranchScope(voucher, branches);
        log.info("Voucher updated: id={}, code={}", voucher.getId(), voucher.getCode());
        return voucherMapper.toResponse(voucher, branchIds);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public VoucherResponse updateStatus(String id, UpdateVoucherStatusRequest request) {
        accessScopeService.assertSystemAccess();
        if (request.getStatus() == EntityStatus.DELETED) {
            throw new BaseException(ErrorCode.VOUCHER_006);
        }

        Voucher voucher = getVoucherOrThrow(id);
        voucher.setStatus(request.getStatus().getValue());
        voucher = voucherRepository.save(voucher);
        List<String> branchIds = getBranchIdsByVoucherId(voucher.getId());
        log.info("Voucher status updated: id={}, code={}, status={}", voucher.getId(), voucher.getCode(), voucher.getStatus());
        return voucherMapper.toResponse(voucher, branchIds);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public void delete(String id) {
        accessScopeService.assertSystemAccess();
        Voucher voucher = getVoucherOrThrow(id);
        if (EntityStatus.DELETED.getValue().equals(voucher.getStatus())) {
            throw new BaseException(ErrorCode.VOUCHER_006);
        }

        voucher.setStatus(EntityStatus.DELETED.getValue());
        voucherRepository.save(voucher);
        log.info("Voucher deleted (soft): id={}, code={}", voucher.getId(), voucher.getCode());
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public VoucherResponse getById(String id) {
        Voucher voucher = getVoucherOrThrow(id);
        return voucherMapper.toResponse(voucher, getBranchIdsByVoucherId(voucher.getId()));
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<VoucherSummaryResponse> getSummaries(String keyword, String status, String discountType,
                                                            String branchId, LocalDateTime activeAt, Pageable pageable) {
        Page<Voucher> vouchers = searchVouchers(keyword, status, discountType, branchId, activeAt, pageable);
        List<VoucherSummaryResponse> content = vouchers.getContent().stream()
                .map(voucherMapper::toSummaryResponse)
                .toList();
        return PageResponse.from(vouchers, content);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<VoucherSummaryResponse> getAvailableForCustomer(String branchId, Pageable pageable) {
        return getAvailableSummariesForCustomer(branchId, pageable);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<VoucherSummaryResponse> getAvailableSummariesForCustomer(String branchId, Pageable pageable) {
        String normalizedBranchId = normalizeOptional(branchId);
        if (normalizedBranchId == null) {
            throw new BaseException(ErrorCode.COM_004);
        }
        branchRepository.findById(normalizedBranchId).orElseThrow(branchNotFound());

        Page<Voucher> vouchers = voucherRepository.search(
                null,
                EntityStatus.ACTIVE.getValue(),
                null,
                normalizedBranchId,
                LocalDateTime.now(),
                pageable
        );

        List<VoucherSummaryResponse> content = vouchers.getContent().stream()
                .map(voucherMapper::toSummaryResponse)
                .toList();
        return PageResponse.from(vouchers, content);
    }

    /**
     * Tra cứu mã ưu đãi theo bộ lọc và thời điểm có hiệu lực khi được cung cấp.
     *
     * @param keyword từ khóa tìm kiếm
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param discountType kiểu tính giảm giá
     * @param branchId định danh chi nhánh
     * @param activeAt thời điểm dùng để lọc dữ liệu còn hiệu lực
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu mã ưu đãi cùng thông tin phân trang
     */
    private Page<Voucher> searchVouchers(String keyword, String status, String discountType,
                                         String branchId, LocalDateTime activeAt, Pageable pageable) {
        String normalizedBranchId = normalizeOptional(branchId);
        if (normalizedBranchId != null) {
            branchRepository.findById(normalizedBranchId).orElseThrow(branchNotFound());
        }
        return voucherRepository.search(
                normalizeOptional(keyword),
                normalizeOptional(status),
                normalizeDiscountType(discountType),
                normalizedBranchId,
                activeAt,
                pageable
        );
    }

    /**
     * Lấy mã ưu đãi hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param id định danh mã ưu đãi
     * @return mã ưu đãi sau khi xử lý
     */
    private Voucher getVoucherOrThrow(String id) {
        return voucherRepository.findById(id).orElseThrow(() -> new BaseException(ErrorCode.VOUCHER_001));
    }

    /**
     * Kiểm tra tính hợp lệ của mã ưu đãi Rules.
     *
     * @param discountType kiểu tính giảm giá
     * @param discountValue giá trị giảm theo loại ưu đãi
     * @param maxDiscountAmount mức giảm tối đa
     * @param minOrderAmount giá trị đơn tối thiểu được áp dụng ưu đãi
     * @param usageLimit tổng số lượt tối đa được sử dụng mã
     * @param usageLimitPerCustomer số lượt tối đa cho mỗi khách
     * @param startAt thời điểm bắt đầu
     * @param endAt thời điểm kết thúc
     */
    private void validateVoucherRules(DiscountType discountType, BigDecimal discountValue, BigDecimal maxDiscountAmount,
                                      BigDecimal minOrderAmount, Integer usageLimit, Integer usageLimitPerCustomer,
                                      LocalDateTime startAt, LocalDateTime endAt) {
        if (startAt == null || endAt == null || !startAt.isBefore(endAt)) {
            throw new BaseException(ErrorCode.VOUCHER_003);
        }
        if (discountType == null || discountValue == null || discountValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BaseException(ErrorCode.VOUCHER_004);
        }
        if (discountType == DiscountType.PERCENTAGE && discountValue.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BaseException(ErrorCode.VOUCHER_004);
        }
        if (discountType == DiscountType.PERCENTAGE
                && maxDiscountAmount != null
                && maxDiscountAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BaseException(ErrorCode.VOUCHER_004);
        }
        if (minOrderAmount != null && minOrderAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BaseException(ErrorCode.VOUCHER_004);
        }
        if (usageLimit != null && usageLimit < 1) {
            throw new BaseException(ErrorCode.VOUCHER_004);
        }
        if (usageLimitPerCustomer != null && usageLimitPerCustomer < 1) {
            throw new BaseException(ErrorCode.VOUCHER_004);
        }
    }

    /**
     * Chuẩn hóa mã trước khi đối chiếu dữ liệu.
     *
     * @param code mã
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    private String normalizeCode(String code) {
        String normalizedCode = normalizeOptional(code);
        if (normalizedCode == null) {
            throw new BaseException(ErrorCode.COM_001);
        }
        return normalizedCode.toUpperCase(Locale.ROOT);
    }

    /**
     * Chuẩn hóa Optional trước khi sử dụng.
     *
     * @param value giá trị
     * @return Optional trước khi sử dụng
     */
    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * Chuẩn hóa kiểu tính giảm giá trước khi sử dụng.
     *
     * @param discountType kiểu tính giảm giá
     * @return kiểu tính giảm giá trước khi sử dụng
     */
    private String normalizeDiscountType(String discountType) {
        String normalized = normalizeOptional(discountType);
        return normalized == null ? null : normalized.toUpperCase(Locale.ROOT);
    }

    /**
     * Chuẩn hóa danh sách định danh chi nhánh trước khi sử dụng.
     *
     * @param branchIds danh sách định danh chi nhánh
     * @return danh sách mã ưu đãi thỏa các điều kiện yêu cầu
     */
    private List<String> normalizeBranchIds(List<String> branchIds) {
        if (branchIds == null || branchIds.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> normalized = new LinkedHashSet<>();
        for (String branchId : branchIds) {
            String trimmed = normalizeOptional(branchId);
            if (trimmed == null || !normalized.add(trimmed)) {
                throw new BaseException(ErrorCode.VOUCHER_007);
            }
        }
        return new ArrayList<>(normalized);
    }

    /**
     * Xác định Branches từ dữ liệu hiện có.
     *
     * @param branchIds danh sách định danh chi nhánh
     * @return danh sách mã ưu đãi thỏa các điều kiện yêu cầu
     */
    private List<Branch> resolveBranches(List<String> branchIds) {
        if (branchIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Branch> branches = branchRepository.findAllById(branchIds);
        if (branches.size() != branchIds.size()) {
            throw branchNotFound().get();
        }

        Map<String, Branch> branchById = new LinkedHashMap<>();
        for (Branch branch : branches) {
            branchById.put(branch.getId(), branch);
        }

        List<Branch> orderedBranches = new ArrayList<>(branchIds.size());
        for (String branchId : branchIds) {
            Branch branch = branchById.get(branchId);
            if (branch == null) {
                throw branchNotFound().get();
            }
            orderedBranches.add(branch);
        }
        return orderedBranches;
    }

    /**
     * Thay thế chi nhánh phạm vi phân quyền.
     *
     * @param voucher mã ưu đãi
     * @param branches danh sách chi nhánh
     */
    private void replaceBranchScope(Voucher voucher, List<Branch> branches) {
        voucherBranchRepository.deleteByVoucherId(voucher.getId());
        voucherBranchRepository.flush();
        if (branches.isEmpty()) {
            return;
        }

        List<VoucherBranch> voucherBranches = branches.stream().map(branch -> {
            VoucherBranch voucherBranch = new VoucherBranch();
            voucherBranch.setVoucher(voucher);
            voucherBranch.setBranch(branch);
            return voucherBranch;
        }).toList();
        voucherBranchRepository.saveAll(voucherBranches);
    }

    /**
     * Lấy định danh chi nhánh danh sách định danh By mã ưu đãi.
     *
     * @param voucherId định danh mã ưu đãi
     * @return danh sách mã ưu đãi thỏa các điều kiện yêu cầu
     */
    private List<String> getBranchIdsByVoucherId(String voucherId) {
        return getBranchIdsByVoucherIds(List.of(voucherId)).getOrDefault(voucherId, Collections.emptyList());
    }

    /**
     * Lấy danh sách định danh chi nhánh danh sách định danh By mã ưu đãi.
     *
     * @param voucherIds danh sách định danh mã ưu đãi
     * @return dữ liệu kết quả được lập chỉ mục theo khóa
     */
    private Map<String, List<String>> getBranchIdsByVoucherIds(Collection<String> voucherIds) {
        if (voucherIds == null || voucherIds.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, List<String>> branchIdsByVoucherId = new LinkedHashMap<>();
        voucherBranchRepository.findByVoucherIdIn(voucherIds).forEach(voucherBranch -> {
            String voucherId = voucherBranch.getVoucher().getId();
            branchIdsByVoucherId.computeIfAbsent(voucherId, ignored -> new ArrayList<>())
                    .add(voucherBranch.getBranch().getId());
        });
        return branchIdsByVoucherId;
    }

    /**
     * Tạo lỗi khi chi nhánh áp dụng ưu đãi không tồn tại.
     *
     * @return lỗi khi chi nhánh áp dụng ưu đãi không tồn tại
     */
    private Supplier<BaseException> branchNotFound() {
        return () -> new BaseException(ErrorCode.BRANCH_001);
    }
}
