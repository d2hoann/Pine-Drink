package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.Cart;
import com.hoandev.pinedrink.entity.CartItem;
import com.hoandev.pinedrink.entity.CartItemTopping;
import com.hoandev.pinedrink.entity.CustomerProfile;
import com.hoandev.pinedrink.entity.Product;
import com.hoandev.pinedrink.entity.ProductVariant;
import com.hoandev.pinedrink.entity.Topping;
import com.hoandev.pinedrink.entity.dto.request.CartItem.AddCartItemRequest;
import com.hoandev.pinedrink.entity.dto.request.CartItem.CartItemToppingRequest;
import com.hoandev.pinedrink.entity.dto.response.CartItem.CartItemResponse;
import com.hoandev.pinedrink.entity.dto.response.CartItem.CartItemToppingResponse;
import com.hoandev.pinedrink.entity.dto.response.CartItem.CartResponse;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.CartMapper;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.CartItemRepository;
import com.hoandev.pinedrink.repository.CartItemToppingRepository;
import com.hoandev.pinedrink.repository.CartRepository;
import com.hoandev.pinedrink.repository.CustomerProfileRepository;
import com.hoandev.pinedrink.repository.ProductRepository;
import com.hoandev.pinedrink.repository.ProductVariantRepository;
import com.hoandev.pinedrink.repository.ToppingRepository;
import com.hoandev.pinedrink.service.BranchVariantDailyStockService;
import com.hoandev.pinedrink.service.CartService;
import com.hoandev.pinedrink.utils.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Triển khai nghiệp vụ giỏ hàng theo hợp đồng của dịch vụ. */
@Service
@Slf4j
public class CartServiceImpl implements CartService {

    private static final String NORMAL = "NORMAL";

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CartItemToppingRepository cartItemToppingRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final BranchRepository branchRepository;
    private final CartEvaluator cartEvaluator;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ToppingRepository toppingRepository;
    private final BranchVariantDailyStockService dailyStockService;
    private final CartMapper cartMapper;

    /**
     * Khởi tạo thành phần xử lý giỏ hàng với các phụ thuộc cần dùng.
     *
     * @param cartRepository repository truy cập giỏ hàng
     * @param cartItemRepository repository truy cập mặt hàng trong giỏ
     * @param cartItemToppingRepository repository truy cập topping của mặt hàng trong giỏ
     * @param customerProfileRepository repository truy cập hồ sơ khách hàng
     * @param branchRepository repository truy cập chi nhánh
     * @param cartEvaluator bộ đối chiếu giá và khả năng bán tại chi nhánh
     * @param productRepository repository truy cập sản phẩm
     * @param productVariantRepository repository truy cập biến thể sản phẩm
     * @param toppingRepository repository truy cập topping
     * @param dailyStockService dịch vụ hạn mức bán theo ngày của biến thể tại chi nhánh được sử dụng
     * @param cartMapper bộ ánh xạ dữ liệu giỏ hàng
     */
    public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository, CartItemToppingRepository cartItemToppingRepository, CustomerProfileRepository customerProfileRepository, BranchRepository branchRepository, CartEvaluator cartEvaluator, ProductRepository productRepository, ProductVariantRepository productVariantRepository, ToppingRepository toppingRepository, BranchVariantDailyStockService dailyStockService, CartMapper cartMapper) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.cartItemToppingRepository = cartItemToppingRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.branchRepository = branchRepository;
        this.cartEvaluator = cartEvaluator;
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.toppingRepository = toppingRepository;
        this.dailyStockService = dailyStockService;
        this.cartMapper = cartMapper;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public CartResponse getActiveCart(String customerId, String branchId) {
        return cartRepository.findByCustomerIdAndBranchIdAndStatus(customerId, branchId, Constants.STATUS_ACTIVE)
                .map(this::toCartResponse)
                .orElseGet(() -> cartMapper.toEmptyResponse(customerId, branchId));
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public CartResponse addItemToCart(String customerId, AddCartItemRequest request) {
        CustomerProfile customer = customerProfileRepository.findById(customerId)
                .orElseThrow(() -> new BaseException(ErrorCode.CUSTOMER_001));

        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new BaseException(ErrorCode.BRANCH_001));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new BaseException(ErrorCode.PRODUCT_001));

        if (!Constants.STATUS_ACTIVE.equals(product.getStatus())) {
            throw new BaseException(ErrorCode.PRODUCT_005);
        }
        if (product.getCategory() == null || !Constants.STATUS_ACTIVE.equals(product.getCategory().getStatus())) {
            throw new BaseException(ErrorCode.PRODUCT_005);
        }

        ProductVariant variant = getVariant(request.getVariantId(), product.getId());


        Cart cart = cartRepository
                .findByCustomerIdAndBranchIdAndStatus(customerId, request.getBranchId(), Constants.STATUS_ACTIVE)
                .orElseGet(() -> createCart(customer, branch));
        assertEnoughStock(cart, variant, null, request.getQuantity());

        String sugarLevel = defaultValue(request.getSugarLevel(), NORMAL);
        String iceLevel = defaultValue(request.getIceLevel(), NORMAL);
        String note = normalizeNote(request.getNote());

        CartItem matchingItem = findMatchingItem(cart, product, variant, sugarLevel, iceLevel, note, request.getToppings());
        if (matchingItem != null) {
            int newQuantity = matchingItem.getQuantity() + request.getQuantity();
            matchingItem.setQuantity(newQuantity);
            cartItemRepository.save(matchingItem);

            log.info("Cart item merged: cartId={}, itemId={}, customerId={}, quantity={}",
                    cart.getId(), matchingItem.getId(), customerId, newQuantity);
            return toCartResponse(cart, matchingItem.getId());
        }

        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setVariant(variant);
        item.setQuantity(request.getQuantity());
        item.setSugarLevel(sugarLevel);
        item.setIceLevel(iceLevel);
        item.setNote(note);

        // Giá được tính theo chi nhánh khi dựng phản hồi giỏ hàng.
        item.setUnitPrice(BigDecimal.ZERO);
        item.setTotalPrice(BigDecimal.ZERO);

        item = cartItemRepository.save(item);

        saveToppings(item, request.getToppings());

        log.info("Cart item added: cartId={}, itemId={}, customerId={}",
                cart.getId(), item.getId(), customerId);

        return toCartResponse(cart, item.getId());
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public CartResponse updateItemQuantity(String customerId, String itemId, int quantity) {
        if (quantity == 0) {
            return removeCartItem(customerId, itemId);
        }
        CartItem item = getOwnedItem(customerId, itemId);
        Cart cart = item.getCart();
        // Chỉ kiểm tra hạn mức khi tăng, để khách luôn giảm được món vượt số lượng còn lại.
        if (quantity > item.getQuantity()) {
            assertEnoughStock(cart, item.getVariant(), itemId, quantity);
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        log.info("Cart item updated: cartId={}, itemId={}, quantity={}", cart.getId(), itemId, quantity);
        return toCartResponse(cart);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public CartResponse removeCartItem(String customerId, String itemId) {
        CartItem item = getOwnedItem(customerId, itemId);
        Cart cart = item.getCart();

        cartItemToppingRepository.deleteByCartItemId(itemId);
        cartItemRepository.delete(item);

        log.info("Cart item removed: cartId={}, itemId={}, customerId={}", cart.getId(), itemId, customerId);
        return toCartResponse(cart);
    }

    /**
     * Lấy mặt hàng thuộc giỏ đang dùng của khách.
     *
     * @param customerId định danh khách hàng
     * @param itemId định danh mặt hàng trong giỏ
     * @return mặt hàng đã kiểm tra quyền sở hữu
     */
    private CartItem getOwnedItem(String customerId, String itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new BaseException(ErrorCode.COM_005));
        if (!item.getCart().getCustomer().getId().equals(customerId)) {
            throw new BaseException(ErrorCode.AUTH_007);
        }
        return item;
    }

    /**
     * Kiểm tra hạn mức còn đủ cho tổng số lượng của biến thể trong giỏ.
     *
     * @param cart giỏ hàng
     * @param variant biến thể cần kiểm tra, có thể rỗng khi sản phẩm không chia biến thể
     * @param excludedItemId mặt hàng đang đổi số lượng, có thể rỗng
     * @param quantity số lượng cần thêm hoặc số lượng mới của mặt hàng đang đổi
     */
    private void assertEnoughStock(Cart cart, ProductVariant variant, String excludedItemId, int quantity) {
        if (variant == null) {
            return;
        }
        int inCart = cartItemRepository.findByCartId(cart.getId()).stream()
                .filter(item -> !item.getId().equals(excludedItemId))
                .filter(item -> item.getVariant() != null && item.getVariant().getId().equals(variant.getId()))
                .mapToInt(CartItem::getQuantity)
                .sum();
        if (dailyStockService.getAvailableQuantity(cart.getBranch().getId(), variant.getId(), LocalDate.now())
                < inCart + quantity) {
            throw new BaseException(ErrorCode.DAILY_STOCK_003);
        }
    }

    /**
     * Tạo giỏ hàng.
     *
     * @param customer khách hàng
     * @param branch chi nhánh
     * @return giỏ hàng sau khi xử lý
     */
    private Cart createCart(CustomerProfile customer, Branch branch) {
        Cart cart = new Cart();
        cart.setCustomer(customer);
        cart.setBranch(branch);
        cart.setStatus(Constants.STATUS_ACTIVE);
        return cartRepository.save(cart);
    }

    /**
     * Lấy biến thể.
     *
     * @param variantId định danh biến thể sản phẩm
     * @param productId định danh sản phẩm
     * @return biến thể sản phẩm sau khi xử lý
     */
    private ProductVariant getVariant(String variantId, String productId) {
        if (variantId == null || variantId.isBlank()) {
            if (!productVariantRepository.findByProductIdAndStatusOrderByDisplayOrder(productId, Constants.STATUS_ACTIVE).isEmpty()) {
                throw new BaseException(ErrorCode.PRODUCT_007);
            }
            return null;
        }

        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new BaseException(ErrorCode.PRODUCT_007));
        if (!variant.getProduct().getId().equals(productId)) {
            throw new BaseException(ErrorCode.PRODUCT_010);
        }
        if (!Constants.STATUS_ACTIVE.equals(variant.getStatus())) {
            throw new BaseException(ErrorCode.PRODUCT_009);
        }
        return variant;
    }

    /**
     * Tìm Matching mặt hàng.
     *
     * @param cart giỏ hàng
     * @param product sản phẩm
     * @param variant biến thể
     * @param sugarLevel mức đường được chọn
     * @param iceLevel mức đá được chọn
     * @param note nội dung ghi chú
     * @param toppings danh sách topping đã chọn
     * @return mặt hàng trong giỏ sau khi xử lý
     */
    private CartItem findMatchingItem(
            Cart cart,
            Product product,
            ProductVariant variant,
            String sugarLevel,
            String iceLevel,
            String note,
            List<CartItemToppingRequest> toppings) {
        return cartItemRepository.findMatchingItems(
                        cart.getId(),
                        product.getId(),
                        variant != null ? variant.getId() : null,
                        sugarLevel,
                        iceLevel,
                        note)
                .stream()
                .filter(item -> hasSameToppings(item, toppings))
                .findFirst()
                .orElse(null);
    }

    /**
     * Kiểm tra sự tồn tại của Same Toppings.
     *
     * @param item mặt hàng
     * @param requests danh sách yêu cầu cần xử lý
     * @return {@code true} nếu điều kiện kiểm tra được đáp ứng
     */
    private boolean hasSameToppings(CartItem item, List<CartItemToppingRequest> requests) {
        List<CartItemTopping> existingToppings = cartItemToppingRepository.findByCartItemId(item.getId());
        List<CartItemToppingRequest> requestedToppings = requests == null ? List.of() : requests;
        if (existingToppings.size() != requestedToppings.size()) {
            return false;
        }

        return requestedToppings.stream().allMatch(request -> existingToppings.stream().anyMatch(existing ->
                existing.getTopping().getId().equals(request.getToppingId())
                        && existing.getQuantity() == request.getQuantity()));
    }

    /**
     * Chuẩn hóa Note trước khi sử dụng.
     *
     * @param note nội dung ghi chú
     * @return Note trước khi sử dụng
     */
    private String normalizeNote(String note) {
        return note == null || note.isBlank() ? null : note.trim();
    }

    /**
     * Lưu Toppings.
     *
     * @param item mặt hàng
     * @param requests danh sách yêu cầu cần xử lý
     */
    private void saveToppings(CartItem item, List<CartItemToppingRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return;
        }

        for (CartItemToppingRequest request : requests) {
            Topping topping = toppingRepository.findById(request.getToppingId())
                    .orElseThrow(() -> new BaseException(ErrorCode.TOPPING_001));
            if (!Constants.STATUS_ACTIVE.equals(topping.getStatus())) {
                throw new BaseException(ErrorCode.TOPPING_003);
            }

            CartItemTopping itemTopping = new CartItemTopping();
            itemTopping.setCartItem(item);
            itemTopping.setTopping(topping);
            itemTopping.setQuantity(request.getQuantity());
            itemTopping.setUnitPrice(topping.getPrice());
            itemTopping.setTotalPrice(topping.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            cartItemToppingRepository.save(itemTopping);
        }
    }

    private CartResponse toCartResponse(Cart cart) {
        return toCartResponse(cart, null);
    }

    /**
     * Cập nhật giá theo chi nhánh rồi dựng phản hồi giỏ hàng.
     *
     * @param cart giỏ hàng
     * @param addedItemId mặt hàng vừa thêm, bị từ chối nếu chi nhánh không bán, có thể rỗng
     * @return giỏ hàng kèm lý do của các mặt hàng không còn bán
     */
    private CartResponse toCartResponse(Cart cart, String addedItemId) {
        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        List<CartItemTopping> toppings = cartItems.isEmpty() ? List.of()
                : cartItemToppingRepository.findByCartItemIdIn(cartItems.stream().map(CartItem::getId).toList());
        Map<String, ErrorCode> problems = cartEvaluator.evaluate(cart.getBranch().getId(), cartItems, toppings).problems();
        if (addedItemId != null && problems.containsKey(addedItemId)) {
            throw new BaseException(problems.get(addedItemId));
        }

        Map<String, List<CartItemTopping>> toppingsByItemId = toppings.stream()
                .collect(Collectors.groupingBy(topping -> topping.getCartItem().getId()));
        List<CartItemResponse> items = cartItems.stream()
                .map(item -> {
                    CartItemResponse response = toItemResponse(item, toppingsByItemId.getOrDefault(item.getId(), List.of()));
                    ErrorCode problem = problems.get(item.getId());
                    response.setAvailable(problem == null);
                    response.setUnavailableReason(problem == null ? null : problem.getMessage());
                    return response;
                })
                .toList();
        return cartMapper.toResponse(cart, items);
    }

    /**
     * Chuyển dữ liệu mặt hàng trong giỏ sang kiểu phản hồi của API.
     *
     * @param item mặt hàng
     * @param toppings danh sách topping đã chọn
     * @return mặt hàng trong giỏ sau khi xử lý
     */
    private CartItemResponse toItemResponse(CartItem item, List<CartItemTopping> toppings) {
        List<CartItemToppingResponse> toppingResponses = toppings.stream()
                .map(cartMapper::toToppingResponse)
                .toList();
        return cartMapper.toItemResponse(item, toppingResponses);
    }

    /**
     * Lấy giá trị mặc định của giá trị.
     *
     * @param value giá trị
     * @param defaultValue giá trị dự phòng khi thiếu dữ liệu
     * @return giá trị mặc định của giá trị
     */
    private String defaultValue(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
