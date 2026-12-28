package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.*;
import com.hoandev.pinedrink.entity.dto.request.Branch.*;
import com.hoandev.pinedrink.entity.dto.response.Branch.*;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.BranchAvailabilityMapper;
import com.hoandev.pinedrink.repository.*;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.BranchAvailabilityService;
import com.hoandev.pinedrink.utils.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Triển khai nghiệp vụ tình trạng bán theo chi nhánh theo hợp đồng của dịch vụ. */
@Service
@Slf4j
public class BranchAvailabilityServiceImpl implements BranchAvailabilityService {

    private final BranchProductAvailabilityRepository branchProductAvailabilityRepository;
    private final BranchToppingAvailabilityRepository branchToppingAvailabilityRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
    private final ToppingRepository toppingRepository;
    private final BranchAvailabilityMapper branchAvailabilityMapper;
    private final AccessScopeService accessScopeService;

    /**
     * Khởi tạo thành phần xử lý tình trạng bán theo chi nhánh với các phụ thuộc cần dùng.
     *
     * @param branchProductAvailabilityRepository repository truy cập tình trạng bán sản phẩm tại chi nhánh
     * @param branchToppingAvailabilityRepository repository truy cập tình trạng bán topping tại chi nhánh
     * @param branchRepository repository truy cập chi nhánh
     * @param productRepository repository truy cập sản phẩm
     * @param toppingRepository repository truy cập topping
     * @param branchAvailabilityMapper bộ ánh xạ dữ liệu tình trạng bán theo chi nhánh
     * @param accessScopeService dịch vụ phạm vi truy cập được sử dụng
     */
    public BranchAvailabilityServiceImpl(BranchProductAvailabilityRepository branchProductAvailabilityRepository, BranchToppingAvailabilityRepository branchToppingAvailabilityRepository, BranchRepository branchRepository, ProductRepository productRepository, ToppingRepository toppingRepository, BranchAvailabilityMapper branchAvailabilityMapper, AccessScopeService accessScopeService) {
        this.branchProductAvailabilityRepository = branchProductAvailabilityRepository;
        this.branchToppingAvailabilityRepository = branchToppingAvailabilityRepository;
        this.branchRepository = branchRepository;
        this.productRepository = productRepository;
        this.toppingRepository = toppingRepository;
        this.branchAvailabilityMapper = branchAvailabilityMapper;
        this.accessScopeService = accessScopeService;
    }

    /**
     * Creates a new product availability entry for a branch.
     * @param branchId the ID of the branch
     * @param request the create request
     * @return the created availability response
     */
    @Override
    @Transactional
    public BranchProductAvailabilityResponse createProductAvailability(String branchId, CreateBranchProductAvailabilityRequest request) {
        accessScopeService.assertCanManageBranch(branchId);
        validateAvailabilityRange(request.getAvailableFrom(), request.getAvailableTo());
        if (branchProductAvailabilityRepository.existsByBranchIdAndProductId(branchId, request.getProductId())) {
            throw new BaseException(ErrorCode.BRANCH_009);
        }
        Branch branch = getBranchOrThrow(branchId);
        Product product = getProductOrThrow(request.getProductId());
        BranchProductAvailability availability = branchAvailabilityMapper.toProductEntity(request, branch, product);
        availability = branchProductAvailabilityRepository.save(availability);
        log.info("Branch product availability created: id={}, branchId={}, productId={}", availability.getId(), branchId, product.getId());
        return branchAvailabilityMapper.toProductResponse(availability);
    }
    /**
     * Updates an existing product availability entry for a branch.
     * @param branchId the ID of the branch
     * @param id the ID of the availability entry
     * @param request the update request
     * @return the updated availability response
     */
    @Override
    @Transactional
    public BranchProductAvailabilityResponse updateProductAvailability(String branchId, String id, UpdateBranchProductAvailabilityRequest request) {
        accessScopeService.assertCanManageBranch(branchId);
        BranchProductAvailability availability = getProductAvailabilityOrThrow(branchId, id);
        Product product = null;
        if (request.getProductId() != null) {
            if (branchProductAvailabilityRepository.existsByBranchIdAndProductIdAndIdNot(branchId, request.getProductId(), id)) {
                throw new BaseException(ErrorCode.BRANCH_009);
            }
            product = getProductOrThrow(request.getProductId());
        }
        branchAvailabilityMapper.updateProductEntity(availability, request, product);
        validateAvailabilityRange(availability.getAvailableFrom(), availability.getAvailableTo());
        availability = branchProductAvailabilityRepository.save(availability);
        log.info("Branch product availability updated: id={}, branchId={}", availability.getId(), branchId);
        return branchAvailabilityMapper.toProductResponse(availability);
    }
    /**
     * Deletes a product availability entry for a branch.
     * @param branchId the ID of the branch
     * @param id the ID of the availability entry
     */
    @Override
    @Transactional
    public void deleteProductAvailability(String branchId, String id) {
        accessScopeService.assertCanManageBranch(branchId);
        BranchProductAvailability availability = getProductAvailabilityOrThrow(branchId, id);
        branchProductAvailabilityRepository.delete(availability);
        log.info("Branch product availability deleted: id={}, branchId={}", id, branchId);
    }
    /**
     * Retrieves a product availability entry for a branch.
     * @param branchId the ID of the branch
     * @param id the ID of the availability entry
     * @return the availability response
     */
    @Override
    @Transactional(readOnly = true)
    public BranchProductAvailabilityResponse getProductAvailability(String branchId, String id) {
        accessScopeService.assertCanAccessBranch(branchId);
        return branchAvailabilityMapper.toProductResponse(getProductAvailabilityOrThrow(branchId, id));
    }
    /**
     * Retrieves all product availability entries for a branch.
     * @param branchId the ID of the branch
     * @return a list of availability responses
     */
    @Override
    @Transactional(readOnly = true)
    public List<BranchProductAvailabilityResponse> getProductAvailabilities(String branchId) {
        accessScopeService.assertCanAccessBranch(branchId);
        return getPublicProductAvailabilities(branchId);
    }
    /**
     * Retrieves a public product availability entry for a branch.
     * @param branchId the ID of the branch
     * @param id the ID of the availability entry
     * @return the availability response
     */
    @Override
    @Transactional(readOnly = true)
    public BranchProductAvailabilityResponse getPublicProductAvailability(String branchId, String id) {
        getBranchOrThrow(branchId);
        BranchProductAvailability availability = branchProductAvailabilityRepository
                .findPublicByIdAndBranchId(id, branchId, Constants.STATUS_ACTIVE, Constants.STATUS_ACTIVE)
                .orElseThrow(() -> new BaseException(ErrorCode.BRANCH_010));
        return branchAvailabilityMapper.toProductResponse(availability);
    }
    /**
     * Retrieves all public product availability entries for a branch.
     * @param branchId the ID of the branch
     * @return a list of availability responses
     */
    @Override
    @Transactional(readOnly = true)
    public List<BranchProductAvailabilityResponse> getPublicProductAvailabilities(String branchId) {
        getBranchOrThrow(branchId);
        return branchProductAvailabilityRepository.findPublicByBranchId(branchId, Constants.STATUS_ACTIVE, Constants.STATUS_ACTIVE).stream()
                .map(branchAvailabilityMapper::toProductResponse)
                .toList();
    }
    /**
     * Creates a new topping availability entry for a branch.
     * @param branchId the ID of the branch
     * @param request the creation request
     * @return the created availability response
     */
    @Override
    @Transactional
    public BranchToppingAvailabilityResponse createToppingAvailability(String branchId, CreateBranchToppingAvailabilityRequest request) {
        accessScopeService.assertCanManageBranch(branchId);
        if (branchToppingAvailabilityRepository.existsByBranchIdAndToppingId(branchId, request.getToppingId())) {
            throw new BaseException(ErrorCode.BRANCH_011);
        }
        Branch branch = getBranchOrThrow(branchId);
        Topping topping = getToppingOrThrow(request.getToppingId());
        BranchToppingAvailability availability = branchAvailabilityMapper.toToppingEntity(request, branch, topping);
        availability = branchToppingAvailabilityRepository.save(availability);
        log.info("Branch topping availability created: id={}, branchId={}, toppingId={}", availability.getId(), branchId, topping.getId());
        return branchAvailabilityMapper.toToppingResponse(availability);
    }
    /**
     * Updates an existing topping availability entry for a branch.
     * @param branchId the ID of the branch
     * @param id the ID of the availability entry
     * @param request the update request
     * @return the updated availability response
     */
    @Override
    @Transactional
    public BranchToppingAvailabilityResponse updateToppingAvailability(String branchId, String id, UpdateBranchToppingAvailabilityRequest request) {
        accessScopeService.assertCanManageBranch(branchId);
        BranchToppingAvailability availability = getToppingAvailabilityOrThrow(branchId, id);
        Topping topping = null;
        if (request.getToppingId() != null) {
            if (branchToppingAvailabilityRepository.existsByBranchIdAndToppingIdAndIdNot(branchId, request.getToppingId(), id)) {
                throw new BaseException(ErrorCode.BRANCH_011);
            }
            topping = getToppingOrThrow(request.getToppingId());
        }
        branchAvailabilityMapper.updateToppingEntity(availability, request, topping);
        availability = branchToppingAvailabilityRepository.save(availability);
        log.info("Branch topping availability updated: id={}, branchId={}", availability.getId(), branchId);
        return branchAvailabilityMapper.toToppingResponse(availability);
    }
    /**
     * Deletes a topping availability entry for a branch.
     * @param branchId the ID of the branch
     * @param id the ID of the availability entry
     */
    @Override
    @Transactional
    public void deleteToppingAvailability(String branchId, String id) {
        accessScopeService.assertCanManageBranch(branchId);
        BranchToppingAvailability availability = getToppingAvailabilityOrThrow(branchId, id);
        branchToppingAvailabilityRepository.delete(availability);
        log.info("Branch topping availability deleted: id={}, branchId={}", id, branchId);
    }
    /**
     * Retrieves a topping availability entry for a branch.
     * @param branchId the ID of the branch
     * @param id the ID of the availability entry
     * @return the availability response
     */
    @Override
    @Transactional(readOnly = true)
    public BranchToppingAvailabilityResponse getToppingAvailability(String branchId, String id) {
        accessScopeService.assertCanAccessBranch(branchId);
        return branchAvailabilityMapper.toToppingResponse(getToppingAvailabilityOrThrow(branchId, id));
    }
    /**
     * Retrieves all topping availability entries for a branch.
     * @param branchId the ID of the branch
     * @return a list of availability responses
     */
    @Override
    @Transactional(readOnly = true)
    public List<BranchToppingAvailabilityResponse> getToppingAvailabilities(String branchId) {
        accessScopeService.assertCanAccessBranch(branchId);
        return getPublicToppingAvailabilities(branchId);
    }
    /**
     * Retrieves a public topping availability entry for a branch.
     * @param branchId the ID of the branch
     * @param id the ID of the availability entry
     * @return the availability response
     */
    @Override
    @Transactional(readOnly = true)
    public BranchToppingAvailabilityResponse getPublicToppingAvailability(String branchId, String id) {
        getBranchOrThrow(branchId);
        return branchAvailabilityMapper.toToppingResponse(getToppingAvailabilityOrThrow(branchId, id));
    }
    /**
     * Retrieves all public topping availability entries for a branch.
     * @param branchId the ID of the branch
     * @return a list of availability responses
     */
    @Override
    @Transactional(readOnly = true)
    public List<BranchToppingAvailabilityResponse> getPublicToppingAvailabilities(String branchId) {
        getBranchOrThrow(branchId);
        return branchToppingAvailabilityRepository.findByBranchId(branchId).stream()
                .map(branchAvailabilityMapper::toToppingResponse)
                .toList();
    }
    /*------PRIVATE METHOD-------*/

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
     * Lấy sản phẩm hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param productId định danh sản phẩm
     * @return sản phẩm sau khi xử lý
     */
    private Product getProductOrThrow(String productId) {
        return productRepository.findById(productId).orElseThrow(() -> new BaseException(ErrorCode.PRODUCT_001));
    }

    /**
     * Lấy topping hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param toppingId định danh topping
     * @return topping sau khi xử lý
     */
    private Topping getToppingOrThrow(String toppingId) {
        return toppingRepository.findById(toppingId).orElseThrow(() -> new BaseException(ErrorCode.TOPPING_001));
    }

    /**
     * Lấy tình trạng bán sản phẩm hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param branchId định danh chi nhánh
     * @param id định danh tình trạng bán theo chi nhánh
     * @return tình trạng bán sản phẩm tại chi nhánh sau khi xử lý
     */
    private BranchProductAvailability getProductAvailabilityOrThrow(String branchId, String id) {
        return branchProductAvailabilityRepository.findByIdAndBranchId(id, branchId)
                .orElseThrow(() -> new BaseException(ErrorCode.BRANCH_008));
    }

    /**
     * Lấy tình trạng bán topping hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param branchId định danh chi nhánh
     * @param id định danh tình trạng bán theo chi nhánh
     * @return tình trạng bán topping tại chi nhánh sau khi xử lý
     */
    private BranchToppingAvailability getToppingAvailabilityOrThrow(String branchId, String id) {
        return branchToppingAvailabilityRepository.findByIdAndBranchId(id, branchId)
                .orElseThrow(() -> new BaseException(ErrorCode.BRANCH_010));
    }

    /**
     * Kiểm tra tính hợp lệ của Availability Range.
     *
     * @param availableFrom thời điểm bắt đầu bán
     * @param availableTo thời điểm kết thúc bán
     */
    private void validateAvailabilityRange(LocalDateTime availableFrom, LocalDateTime availableTo) {
        if (availableFrom != null && availableTo != null && !availableFrom.isBefore(availableTo)) {
            throw new BaseException(ErrorCode.BRANCH_012);
        }
    }
}
