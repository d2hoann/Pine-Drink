package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Category;
import com.hoandev.pinedrink.entity.Product;
import com.hoandev.pinedrink.entity.dto.request.Product.CreateProductRequest;
import com.hoandev.pinedrink.entity.dto.request.Product.UpdateProductRequest;
import com.hoandev.pinedrink.entity.dto.request.Product.UpdateProductStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductSummaryResponse;
import com.hoandev.pinedrink.entity.enums.CategoryStatus;
import com.hoandev.pinedrink.entity.enums.FileVisibility;
import com.hoandev.pinedrink.entity.enums.ProductStatus;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.ProductMapper;
import com.hoandev.pinedrink.repository.CategoryRepository;
import com.hoandev.pinedrink.repository.ProductRepository;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.FileStorageService;
import com.hoandev.pinedrink.service.ProductService;
import com.hoandev.pinedrink.utils.CodeGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Triển khai nghiệp vụ sản phẩm theo hợp đồng của dịch vụ. */
@Service
@Slf4j
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final AccessScopeService accessScopeService;
    private final CodeGenerator codeGenerator;
    private final FileStorageService fileStorageService;

    /**
     * Khởi tạo thành phần xử lý sản phẩm với các phụ thuộc cần dùng.
     *
     * @param productRepository repository truy cập sản phẩm
     * @param categoryRepository repository truy cập danh mục sản phẩm
     * @param productMapper bộ ánh xạ dữ liệu sản phẩm
     * @param accessScopeService dịch vụ phạm vi truy cập được sử dụng
     * @param codeGenerator bộ sinh mã nghiệp vụ
     * @param fileStorageService dịch vụ lưu trữ tệp được sử dụng
     */
    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository, ProductMapper productMapper, AccessScopeService accessScopeService, CodeGenerator codeGenerator, FileStorageService fileStorageService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
        this.accessScopeService = accessScopeService;
        this.codeGenerator = codeGenerator;
        this.fileStorageService = fileStorageService;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        return create(request, null);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ProductResponse create(CreateProductRequest request, MultipartFile imageFile) {
        accessScopeService.assertSystemAccess();
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new BaseException(ErrorCode.PRODUCT_004));
        validateActiveCategory(category);
        String productCode = resolveCreateCode();
        Product product = productMapper.toEntity(request, category);
        String uploadedImageUrl = uploadProductImage(imageFile);
        if (uploadedImageUrl != null) {
            product.setImageUrl(uploadedImageUrl);
        }
        product.setCode(productCode);
        product.setStatus(ProductStatus.ACTIVE.getValue());
        try {
            product = productRepository.save(product);
            log.info("Product created: id={}, code={}", product.getId(), product.getCode());
            return productMapper.toResponse(product);
        } catch (RuntimeException ex) {
            deleteManagedProductImage(uploadedImageUrl);
            throw ex;
        }
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ProductResponse update(String id, UpdateProductRequest request) {
        return update(id, request, null);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ProductResponse update(String id, UpdateProductRequest request, MultipartFile imageFile) {
        accessScopeService.assertSystemAccess();
        Product product = getProductOrThrow(id);
        String oldImageUrl = product.getImageUrl();
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new BaseException(ErrorCode.PRODUCT_004));
            validateActiveCategory(category);
            product.setCategory(category);
        }
        productMapper.updateEntity(product, request);
        String uploadedImageUrl = uploadProductImage(imageFile);
        if (uploadedImageUrl != null) {
            product.setImageUrl(uploadedImageUrl);
        }
        String newImageUrl = product.getImageUrl();
        try {
            product = productRepository.save(product);
            deleteReplacedProductImage(oldImageUrl, newImageUrl);
            log.info("Product updated: id={}, code={}", product.getId(), product.getCode());
            return productMapper.toResponse(product);
        } catch (RuntimeException ex) {
            if (uploadedImageUrl != null) {
                deleteManagedProductImage(uploadedImageUrl);
            }
            throw ex;
        }
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ProductResponse updateStatus(String id, UpdateProductStatusRequest request) {
        accessScopeService.assertSystemAccess();
        Product product = getProductOrThrow(id);
        if (ProductStatus.ACTIVE.getValue().equals(request.getStatus().getValue())) {
            validateActiveCategory(product.getCategory());
        }
        product.setStatus(request.getStatus().getValue());
        product = productRepository.save(product);
        log.info("Product status updated: id={}, code={}, status={}", product.getId(), product.getCode(), product.getStatus());
        return productMapper.toResponse(product);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public void delete(String id) {
        accessScopeService.assertSystemAccess();
        Product product = getProductOrThrow(id);
        if (ProductStatus.INACTIVE.getValue().equals(product.getStatus())) {
            throw new BaseException(ErrorCode.PRODUCT_005);
        }
        product.setStatus(ProductStatus.INACTIVE.getValue());
        productRepository.save(product);
        log.info("Product deleted (soft): id={}, code={}", product.getId(), product.getCode());
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(String id) {
        return productMapper.toResponse(getProductOrThrow(id));
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> getSummaries(String keyword, String categoryId, String status, Pageable pageable) {
        Page<ProductSummaryResponse> products = productRepository.searchProductSummaries(keyword, categoryId, status, pageable);
        return PageResponse.from(products);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getAll(String keyword, String categoryId, String status, Pageable pageable) {
        Page<Product> products = productRepository.searchProducts(
                keyword,
                categoryId,
                status,
                ProductStatus.ACTIVE.getValue().equals(status) ? ProductStatus.ACTIVE.getValue() : null,
                pageable);
        List<ProductResponse> content = products.getContent().stream()
                .map(productMapper::toResponse)
                .toList();
        return PageResponse.from(products, content);
    }

    /**
     * Lấy sản phẩm hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param id định danh sản phẩm
     * @return sản phẩm sau khi xử lý
     */
    private Product getProductOrThrow(String id) {
        return productRepository.findById(id).orElseThrow(() -> new BaseException(ErrorCode.PRODUCT_001));
    }

    /**
     * Xác định mã nghiệp vụ khi tạo sản phẩm.
     *
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    private String resolveCreateCode() {
        String generatedCode = codeGenerator.generate("PR", "PRODUCT");
        if (productRepository.existsByCode(generatedCode)) {
            throw new BaseException(ErrorCode.PRODUCT_002);
        }
        return generatedCode;
    }

    /**
     * Kiểm tra tính hợp lệ của đang hoạt động danh mục sản phẩm.
     *
     * @param category danh mục sản phẩm
     */
    private void validateActiveCategory(Category category) {
        if (!CategoryStatus.ACTIVE.getValue().equals(category.getStatus())) {
            throw new BaseException(ErrorCode.PRODUCT_004);
        }
    }

    /**
     * Tải ảnh sản phẩm vào kho công khai khi biểu mẫu có gửi tệp ảnh.
     *
     * @param imageFile tệp ảnh tải lên, nếu có
     * @return URL ảnh đã lưu hoặc {@code null} nếu không có tệp
     */
    private String uploadProductImage(MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }
        return fileStorageService.uploadFile(imageFile, "products", FileVisibility.PUBLIC);
    }

    /**
     * Xóa ảnh trước đó khỏi kho khi URL ảnh đã thay đổi.
     *
     * @param oldImageUrl URL ảnh trước khi cập nhật
     * @param newImageUrl URL ảnh sau khi cập nhật
     */
    private void deleteReplacedProductImage(String oldImageUrl, String newImageUrl) {
        if (oldImageUrl == null || oldImageUrl.isBlank()) {
            return;
        }
        if (oldImageUrl.equals(newImageUrl)) {
            return;
        }
        deleteManagedProductImage(oldImageUrl);
    }

    /**
     * Xóa ảnh khỏi kho nếu URL thuộc thư mục được ứng dụng quản lý.
     *
     * @param imageUrl ảnh địa chỉ URL
     */
    private void deleteManagedProductImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }
        if (!isManagedProductImage(imageUrl)) {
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
    private boolean isManagedProductImage(String imageUrl) {
        return imageUrl.startsWith("products/") || imageUrl.contains("/products/");
    }
}
