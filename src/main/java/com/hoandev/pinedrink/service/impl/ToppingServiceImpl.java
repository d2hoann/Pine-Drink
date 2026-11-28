package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Topping;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.CreateToppingRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateToppingRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateToppingStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ToppingResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ToppingSummaryResponse;
import com.hoandev.pinedrink.entity.enums.FileVisibility;
import com.hoandev.pinedrink.entity.enums.ToppingStatus;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.ToppingMapper;
import com.hoandev.pinedrink.repository.ToppingRepository;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.FileStorageService;
import com.hoandev.pinedrink.service.ToppingService;
import com.hoandev.pinedrink.utils.CodeGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Triển khai nghiệp vụ topping theo hợp đồng của dịch vụ. */
@Service
@Slf4j
public class ToppingServiceImpl implements ToppingService {
    private final ToppingRepository toppingRepository;
    private final ToppingMapper toppingMapper;
    private final AccessScopeService accessScopeService;
    private final CodeGenerator codeGenerator;
    private final FileStorageService fileStorageService;

    /**
     * Khởi tạo thành phần xử lý topping với các phụ thuộc cần dùng.
     *
     * @param toppingRepository repository truy cập topping
     * @param toppingMapper bộ ánh xạ dữ liệu topping
     * @param accessScopeService dịch vụ phạm vi truy cập được sử dụng
     * @param codeGenerator bộ sinh mã nghiệp vụ
     * @param fileStorageService dịch vụ lưu trữ tệp được sử dụng
     */
    public ToppingServiceImpl(ToppingRepository toppingRepository, ToppingMapper toppingMapper, AccessScopeService accessScopeService, CodeGenerator codeGenerator, FileStorageService fileStorageService) {
        this.toppingRepository = toppingRepository;
        this.toppingMapper = toppingMapper;
        this.accessScopeService = accessScopeService;
        this.codeGenerator = codeGenerator;
        this.fileStorageService = fileStorageService;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ToppingResponse create(CreateToppingRequest request) {
        return create(request, null);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ToppingResponse create(CreateToppingRequest request, MultipartFile imageFile) {
        accessScopeService.assertSystemAccess();
        String toppingCode = resolveCreateCode();
        Topping topping = toppingMapper.toEntity(request);
        String uploadedImageUrl = uploadToppingImage(imageFile);
        if (uploadedImageUrl != null) {
            topping.setImageUrl(uploadedImageUrl);
        }
        topping.setCode(toppingCode);
        topping.setStatus(ToppingStatus.ACTIVE.getValue());
        try {
            topping = toppingRepository.save(topping);
            log.info("Topping created: id={}, code={}", topping.getId(), topping.getCode());
            return toppingMapper.toResponse(topping);
        } catch (RuntimeException ex) {
            deleteManagedToppingImage(uploadedImageUrl);
            throw ex;
        }
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ToppingResponse update(String id, UpdateToppingRequest request) {
        return update(id, request, null);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ToppingResponse update(String id, UpdateToppingRequest request, MultipartFile imageFile) {
        accessScopeService.assertSystemAccess();
        Topping topping = getToppingOrThrow(id);
        String oldImageUrl = topping.getImageUrl();
        toppingMapper.updateEntity(topping, request);
        String uploadedImageUrl = uploadToppingImage(imageFile);
        if (uploadedImageUrl != null) {
            topping.setImageUrl(uploadedImageUrl);
        }
        String newImageUrl = topping.getImageUrl();
        try {
            topping = toppingRepository.save(topping);
            deleteReplacedToppingImage(oldImageUrl, newImageUrl);
            log.info("Topping updated: id={}, code={}", topping.getId(), topping.getCode());
            return toppingMapper.toResponse(topping);
        } catch (RuntimeException ex) {
            if (uploadedImageUrl != null) {
                deleteManagedToppingImage(uploadedImageUrl);
            }
            throw ex;
        }
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ToppingResponse updateStatus(String id, UpdateToppingStatusRequest request) {
        accessScopeService.assertSystemAccess();
        Topping topping = getToppingOrThrow(id);
        topping.setStatus(request.getStatus().getValue());
        topping = toppingRepository.save(topping);
        log.info("Topping status updated: id={}, code={}, status={}", topping.getId(), topping.getCode(), topping.getStatus());
        return toppingMapper.toResponse(topping);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public void delete(String id) {
        accessScopeService.assertSystemAccess();
        Topping topping = getToppingOrThrow(id);
        if (ToppingStatus.INACTIVE.getValue().equals(topping.getStatus())) {
            throw new BaseException(ErrorCode.TOPPING_003);
        }
        topping.setStatus(ToppingStatus.INACTIVE.getValue());
        toppingRepository.save(topping);
        log.info("Topping deleted (soft): id={}, code={}", topping.getId(), topping.getCode());
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public ToppingResponse getById(String id) {
        return toppingMapper.toResponse(getToppingOrThrow(id));
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ToppingSummaryResponse> getAll(Pageable pageable) {
        Page<Topping> toppings = toppingRepository.findAll(pageable);
        List<ToppingSummaryResponse> content = toppings.getContent().stream().map(toppingMapper::toSummaryResponse).toList();
        return PageResponse.from(toppings, content);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public List<ToppingSummaryResponse> getAllActive() {
        return toppingRepository.findByStatus(ToppingStatus.ACTIVE.getValue())
                .stream()
                .map(toppingMapper::toSummaryResponse)
                .toList();
    }

    /**
     * Lấy topping hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param id định danh topping
     * @return topping sau khi xử lý
     */
    private Topping getToppingOrThrow(String id) {
        return toppingRepository.findById(id).orElseThrow(() -> new BaseException(ErrorCode.TOPPING_001));
    }

    /**
     * Xác định mã nghiệp vụ khi tạo topping.
     *
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    private String resolveCreateCode() {
        String generatedCode = codeGenerator.generate("TP", "TOPPING");
        if (toppingRepository.existsByCode(generatedCode)) {
            throw new BaseException(ErrorCode.TOPPING_002);
        }
        return generatedCode;
    }

    /**
     * Tải ảnh topping vào kho công khai khi biểu mẫu có gửi tệp ảnh.
     *
     * @param imageFile tệp ảnh tải lên, nếu có
     * @return URL ảnh đã lưu hoặc {@code null} nếu không có tệp
     */
    private String uploadToppingImage(MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }
        return fileStorageService.uploadFile(imageFile, "toppings", FileVisibility.PUBLIC);
    }

    /**
     * Xóa ảnh trước đó khỏi kho khi URL ảnh đã thay đổi.
     *
     * @param oldImageUrl URL ảnh trước khi cập nhật
     * @param newImageUrl URL ảnh sau khi cập nhật
     */
    private void deleteReplacedToppingImage(String oldImageUrl, String newImageUrl) {
        if (oldImageUrl == null || oldImageUrl.isBlank()) {
            return;
        }
        if (oldImageUrl.equals(newImageUrl)) {
            return;
        }
        deleteManagedToppingImage(oldImageUrl);
    }

    /**
     * Xóa ảnh khỏi kho nếu URL thuộc thư mục được ứng dụng quản lý.
     *
     * @param imageUrl ảnh địa chỉ URL
     */
    private void deleteManagedToppingImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }
        if (!isManagedToppingImage(imageUrl)) {
            return;
        }
        fileStorageService.deleteFile(imageUrl);
    }

    /**
     * Kiểm tra URL để xác định ảnh thuộc thư mục do ứng dụng quản lý.
     *
     * @param imageUrl ảnh địa chỉ URL
     * @return {@code true} nếu điều kiện kiểm tra được đáp ứng
     */
    private boolean isManagedToppingImage(String imageUrl) {
        return imageUrl.startsWith("toppings/") || imageUrl.contains("/toppings/");
    }
}
