package com.fsa.franchise.product_service.service;

import com.fsa.franchise.product_service.dto.request.CancelOrderRequest;
import com.fsa.franchise.product_service.dto.request.CancelProductRequest;
import com.fsa.franchise.product_service.dto.request.OrderCreateRequest;
import com.fsa.franchise.product_service.dto.request.OrderUpdateStatusRequest;
import com.fsa.franchise.product_service.dto.request.PaymentCallbackRequest;
import com.fsa.franchise.product_service.dto.request.PosOrderRequest;
import com.fsa.franchise.product_service.dto.response.*;

import java.time.LocalDate;
import java.util.UUID;

public interface OrderService {
        OrderResponse createOrder(OrderCreateRequest request, UUID customerId);

        OrderHistoryResponse getOrderHistorySummary(UUID customerId, int page, int pageSize, String status,
                        LocalDate fromDate, LocalDate toDate);

        OrderDetailResponse getOrderDetail(UUID orderId, UUID customerId);

        OrderListResponse getOrderListForManager(UUID franchiseId, int page, int pageSize, String status,
                        LocalDate fromDate, LocalDate toDate);

        OrderResponse cancelProduct(CancelProductRequest request, String changedBy);

        OrderStatusResponse getOrderStatus(UUID orderId);

        OrderResponse cancelOrder(UUID orderId, CancelOrderRequest request, UUID customerId);

        OrderResponse processPaymentCallback(UUID orderId, PaymentCallbackRequest request);

        OrderResponse createPosOrder(PosOrderRequest request, UUID franchiseId, String staffId);

        OrderResponse updateOrderStatus(UUID orderId, OrderUpdateStatusRequest request, String staffId);
}