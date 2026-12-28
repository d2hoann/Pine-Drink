package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Account;
import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.ChatRoom;
import com.hoandev.pinedrink.entity.Order;
import com.hoandev.pinedrink.entity.dto.request.Chat.CreateChatRoomRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Chat.ChatRoomResponse;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.ChatMapper;
import com.hoandev.pinedrink.realtime.RealtimeEvent;
import com.hoandev.pinedrink.realtime.RealtimeEventFactory;
import com.hoandev.pinedrink.realtime.RealtimeEventType;
import com.hoandev.pinedrink.realtime.RealtimePublishService;
import com.hoandev.pinedrink.repository.AccountRepository;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.ChatRoomRepository;
import com.hoandev.pinedrink.repository.OrderRepository;
import com.hoandev.pinedrink.security.scope.AccessScopeContext;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.ChatAccessService;
import com.hoandev.pinedrink.service.ChatRoomService;
import com.hoandev.pinedrink.utils.CodeGenerator;
import com.hoandev.pinedrink.utils.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Triển khai nghiệp vụ cuộc trò chuyện theo hợp đồng của dịch vụ. */
@Service
@Slf4j
public class ChatRoomServiceImpl implements ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final AccountRepository accountRepository;
    private final BranchRepository branchRepository;
    private final OrderRepository orderRepository;
    private final ChatAccessService chatAccessService;
    private final ChatMapper chatMapper;
    private final CodeGenerator codeGenerator;
    private final AccessScopeService accessScopeService;
    private final RealtimeEventFactory eventFactory;
    private final RealtimePublishService realtimePublishService;

    /**
     * Khởi tạo thành phần xử lý cuộc trò chuyện với các phụ thuộc cần dùng.
     *
     * @param chatRoomRepository repository truy cập cuộc trò chuyện
     * @param accountRepository repository truy cập tài khoản
     * @param branchRepository repository truy cập chi nhánh
     * @param orderRepository repository truy cập đơn hàng
     * @param chatAccessService dịch vụ quyền truy cập cuộc trò chuyện được sử dụng
     * @param chatMapper bộ ánh xạ dữ liệu trò chuyện
     * @param codeGenerator bộ sinh mã nghiệp vụ
     * @param accessScopeService dịch vụ phạm vi truy cập được sử dụng
     * @param eventFactory bộ tạo sự kiện cần phát
     * @param realtimePublishService dịch vụ sự kiện thời gian thực Publish được sử dụng
     */
    public ChatRoomServiceImpl(ChatRoomRepository chatRoomRepository, AccountRepository accountRepository, BranchRepository branchRepository, OrderRepository orderRepository, ChatAccessService chatAccessService, ChatMapper chatMapper, CodeGenerator codeGenerator, AccessScopeService accessScopeService, RealtimeEventFactory eventFactory, RealtimePublishService realtimePublishService) {
        this.chatRoomRepository = chatRoomRepository;
        this.accountRepository = accountRepository;
        this.branchRepository = branchRepository;
        this.orderRepository = orderRepository;
        this.chatAccessService = chatAccessService;
        this.chatMapper = chatMapper;
        this.codeGenerator = codeGenerator;
        this.accessScopeService = accessScopeService;
        this.eventFactory = eventFactory;
        this.realtimePublishService = realtimePublishService;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public ChatRoomResponse create(CreateChatRoomRequest request, String customerAccountId) {
        Branch branch = resolveConversationBranch(request);
        return chatRoomRepository.findByCustomerAccountIdAndBranchIdAndStatus(customerAccountId, branch.getId(), Constants.STATUS_ACTIVE)
                .map(existingRoom -> chatMapper.toRoomResponse(refreshConversationMetadata(existingRoom, request)))
                .orElseGet(() -> chatMapper.toRoomResponse(createNewRoom(request, customerAccountId, branch)));
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public ChatRoomResponse getById(String roomId, String accountId) {
        ChatRoom room = getRoomOrThrow(roomId);
        chatAccessService.assertCanAccessRoom(room, accountId);
        return chatMapper.toRoomResponse(room);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ChatRoomResponse> getMyRooms(String accountId, Pageable pageable) {
        Page<ChatRoom> rooms = chatRoomRepository
                .findByCustomerAccountIdAndStatusOrderByLastMessageAtDescCreatedAtDesc(accountId, Constants.STATUS_ACTIVE, pageable);
        List<ChatRoomResponse> content = rooms.getContent().stream()
                .map(chatMapper::toRoomResponse)
                .toList();
        return PageResponse.from(rooms, content);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ChatRoomResponse> getBranchRooms(String branchId, Pageable pageable) {
        AccessScopeContext scope = accessScopeService.resolveCurrentScope();
        Page<ChatRoom> rooms;
        if (branchId != null && !branchId.isBlank()) {
            accessScopeService.assertCanAccessBranch(branchId);
            rooms = chatRoomRepository.findByBranchIdAndStatusOrderByLastMessageAtDescCreatedAtDesc(branchId, Constants.STATUS_ACTIVE, pageable);
        } else if (scope.fullAccess()) {
            rooms = chatRoomRepository.findByStatusOrderByLastMessageAtDescCreatedAtDesc(Constants.STATUS_ACTIVE, pageable);
        } else if (!scope.branchIds().isEmpty()) {
            String firstBranchId = scope.branchIds().iterator().next();
            rooms = chatRoomRepository.findByBranchIdAndStatusOrderByLastMessageAtDescCreatedAtDesc(firstBranchId, Constants.STATUS_ACTIVE, pageable);
        } else {
            throw new BaseException(ErrorCode.AUTH_007);
        }
        List<ChatRoomResponse> content = rooms.getContent().stream()
                .map(chatMapper::toRoomResponse)
                .toList();
        return PageResponse.from(rooms, content);
    }

    /**
     * Tạo New cuộc trò chuyện.
     *
     * @param request dữ liệu để tạo cuộc trò chuyện
     * @param customerAccountId định danh khách hàng tài khoản
     * @param branch chi nhánh
     * @return cuộc trò chuyện sau khi xử lý
     */
    private ChatRoom createNewRoom(CreateChatRoomRequest request, String customerAccountId, Branch branch) {
        Account customer = accountRepository.findById(customerAccountId)
                .orElseThrow(() -> new BaseException(ErrorCode.AUTH_012));

        ChatRoom room = new ChatRoom();
        room.setRoomCode(codeGenerator.generate("CH", customerAccountId));
        room.setCustomerAccount(customer);
        room.setBranch(branch);
        room.setTitle(request.title());

        if (request.orderId() != null && !request.orderId().isBlank()) {
            Order order = getViewableOrder(request.orderId());
            room.setOrder(order);
        }

        ChatRoom saved = chatRoomRepository.save(room);
        publishBranchRoomEvent(saved, chatMapper.toRoomResponse(saved), customerAccountId, RealtimeEventType.CHAT_ROOM_CREATED);
        return saved;
    }

    /**
     * Xác định Conversation chi nhánh từ dữ liệu hiện có.
     *
     * @param request dữ liệu để tạo cuộc trò chuyện
     * @return chi nhánh sau khi xử lý
     */
    private Branch resolveConversationBranch(CreateChatRoomRequest request) {
        if (request.branchId() != null && !request.branchId().isBlank()) {
            return branchRepository.findById(request.branchId())
                    .orElseThrow(() -> new BaseException(ErrorCode.BRANCH_001));
        }
        if (request.orderId() != null && !request.orderId().isBlank()) {
            Order order = getViewableOrder(request.orderId());
            return order.getBranch();
        }
        throw new BaseException(ErrorCode.COM_004, "Branch or order is required to start a chat conversation");
    }

    /**
     * Làm mới Conversation Metadata.
     *
     * @param room cuộc trò chuyện
     * @param request dữ liệu để tạo cuộc trò chuyện
     * @return cuộc trò chuyện sau khi xử lý
     */
    private ChatRoom refreshConversationMetadata(ChatRoom room, CreateChatRoomRequest request) {
        boolean changed = false;
        if ((room.getTitle() == null || room.getTitle().isBlank()) && request.title() != null && !request.title().isBlank()) {
            room.setTitle(request.title());
            changed = true;
        }
        if (room.getOrder() == null && request.orderId() != null && !request.orderId().isBlank()) {
            Order order = getViewableOrder(request.orderId());
            room.setOrder(order);
            changed = true;
        }
        return changed ? chatRoomRepository.save(room) : room;
    }

    /**
     * Phát sự kiện chi nhánh cuộc trò chuyện sự kiện.
     *
     * @param room cuộc trò chuyện
     * @param response phản hồi
     * @param actorAccountId định danh tài khoản thao tác
     * @param eventType sự kiện loại
     */
    private void publishBranchRoomEvent(ChatRoom room, ChatRoomResponse response, String actorAccountId, String eventType) {
        if (room.getBranch() == null) {
            return;
        }
        RealtimeEvent<ChatRoomResponse> event = eventFactory.create(
                eventType,
                actorAccountId,
                "CHAT_ROOM",
                room.getId(),
                response
        );
        realtimePublishService.publishBranchChatRoomEvent(room.getBranch().getId(), event);
    }

    /**
     * Lấy đơn hàng gắn với cuộc trò chuyện, chỉ nhận đơn người tạo được phép xem.
     *
     * @param orderId định danh đơn hàng
     * @return đơn hàng đã kiểm tra quyền
     */
    private Order getViewableOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BaseException(ErrorCode.COM_005, "Order not found"));
        accessScopeService.assertCanViewOrder(order);
        return order;
    }

    /**
     * Lấy cuộc trò chuyện hoặc báo lỗi nghiệp vụ nếu không tìm thấy.
     *
     * @param roomId định danh cuộc trò chuyện
     * @return cuộc trò chuyện sau khi xử lý
     */
    private ChatRoom getRoomOrThrow(String roomId) {
        return chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new BaseException(ErrorCode.CHAT_001));
    }
}
