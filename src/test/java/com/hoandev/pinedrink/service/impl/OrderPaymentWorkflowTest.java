package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.Order;
import com.hoandev.pinedrink.entity.dto.request.Order.UpdateOrderStatusRequest;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.mapper.OrderMapper;
import com.hoandev.pinedrink.repository.OrderItemRepository;
import com.hoandev.pinedrink.repository.OrderRepository;
import com.hoandev.pinedrink.repository.OrderStatusHistoryRepository;
import com.hoandev.pinedrink.service.PaymentService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderPaymentWorkflowTest {
    @Mock private OrderRepository orderRepository;
    @Mock private OrderItemRepository orderItemRepository;
    @Mock private OrderStatusHistoryRepository orderStatusHistoryRepository;
    @Mock private PaymentService paymentService;
    @Spy private OrderMapper orderMapper = new OrderMapper();
    @InjectMocks private OrderServiceImpl service;
    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order();
        order.setId("cod-order");
        order.setOrderCode("COD-001");
        order.setStatus("PENDING");
        order.setOrderType("DELIVERY");
        order.setPaymentMethod("COD");
        order.setPaymentStatus("UNPAID");
        order.setCreatedAt(LocalDateTime.now());
        Branch branch = new Branch();
        branch.setId("branch-1");
        order.setBranch(branch);
        when(orderRepository.findByIdForUpdate(order.getId())).thenReturn(Optional.of(order));
        lenient().when(orderRepository.save(any(Order.class))).thenAnswer(call -> call.getArgument(0));
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach
    void tearDown() {
        TransactionSynchronizationManager.clearSynchronization();
    }

    @Test
    void codCanBeConfirmedPreparedAndDeliveredWhileUnpaid() {
        for (String status : new String[]{"CONFIRMED", "PREPARING", "READY", "DELIVERING"}) {
            var response = service.updateOrderStatus(order.getId(), request(status, null));
            assertEquals(status, response.getStatus());
            assertEquals("UNPAID", response.getPaymentStatus());
        }
        verifyNoInteractions(paymentService);
    }

    @Test
    void completingCodRecordsPaymentOnceAndReturnsPaidOrder() {
        order.setStatus("DELIVERING");
        when(paymentService.recordOfflinePayment(any())).thenAnswer(call -> {
            order.setPaymentStatus("PAID");
            return null;
        });
        var response = service.updateOrderStatus(order.getId(), request("COMPLETED", "COD"));
        assertEquals("COMPLETED", response.getStatus());
        assertEquals("PAID", response.getPaymentStatus());
        verify(paymentService).recordOfflinePayment(argThat(request ->
                order.getId().equals(request.getOrderId()) && "COD".equals(request.getPaymentMethod())));
        assertThrows(BaseException.class, () -> service.updateOrderStatus(order.getId(), request("COMPLETED", "COD")));
        verifyNoMoreInteractions(paymentService);
    }

    @Test
    void completingCodRequiresAnExplicitPaymentAcknowledgement() {
        order.setStatus("DELIVERING");
        assertThrows(BaseException.class, () -> service.updateOrderStatus(order.getId(), request("COMPLETED", null)));
        assertEquals("DELIVERING", order.getStatus());
        assertEquals("UNPAID", order.getPaymentStatus());
        verifyNoInteractions(paymentService);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void failedCollectionDoesNotCompleteTheOrder() {
        order.setStatus("DELIVERING");
        when(paymentService.recordOfflinePayment(any())).thenThrow(new IllegalStateException("Payment unavailable"));
        assertThrows(IllegalStateException.class, () -> service.updateOrderStatus(order.getId(), request("COMPLETED", "COD")));
        assertEquals("DELIVERING", order.getStatus());
        assertNull(order.getCompletedAt());
        verify(orderRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"CASH", "BANK_TRANSFER", "MOMO", "VNPAY", "VNPAY_QR"})
    void upfrontMethodsCannotBeConfirmedWhileUnpaid(String method) {
        order.setPaymentMethod(method);
        assertThrows(BaseException.class, () -> service.updateOrderStatus(order.getId(), request("CONFIRMED", null)));
        assertEquals("PENDING", order.getStatus());
        verifyNoInteractions(paymentService);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void paidMomoCanBeConfirmedAndCompletedWithoutAnOfflineCharge() {
        order.setPaymentMethod("MOMO");
        order.setPaymentStatus("PAID");
        assertEquals("CONFIRMED", service.updateOrderStatus(order.getId(), request("CONFIRMED", null)).getStatus());
        order.setStatus("DELIVERING");
        assertEquals("COMPLETED", service.updateOrderStatus(order.getId(), request("COMPLETED", null)).getStatus());
        verifyNoInteractions(paymentService);
    }

    @Test
    void unpaidUpfrontOrderCanStillBeRejected() {
        order.setPaymentMethod("MOMO");
        assertEquals("REJECTED", service.updateOrderStatus(order.getId(), request("REJECTED", null)).getStatus());
        assertEquals("UNPAID", order.getPaymentStatus());
        verifyNoInteractions(paymentService);
    }

    private UpdateOrderStatusRequest request(String status, String method) {
        return UpdateOrderStatusRequest.builder().status(status).paymentMethod(method).build();
    }
}
