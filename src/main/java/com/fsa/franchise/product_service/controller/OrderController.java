package com.fsa.franchise.product_service.controller;

import com.fsa.franchise.product_service.dto.request.CancelOrderRequest;
import com.fsa.franchise.product_service.dto.request.CancelProductRequest;
import com.fsa.franchise.product_service.dto.request.OrderCreateRequest;
import com.fsa.franchise.product_service.dto.request.OrderUpdateStatusRequest;
import com.fsa.franchise.product_service.dto.request.PaymentCallbackRequest;
import com.fsa.franchise.product_service.dto.response.*;
import com.fsa.franchise.product_service.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderCreateRequest request) {

        UUID currentCustomerId = UUID.fromString("bff27635-585f-471f-ae63-0ccc64536b6d");

        OrderResponse response = orderService.createOrder(request, currentCustomerId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/history")
    public ResponseEntity<OrderHistoryResponse> getOrderHistorySummary(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        String customerIdString = SecurityContextHolder.getContext().getAuthentication().getName();
        UUID currentCustomerId;
        try {
            currentCustomerId = UUID.fromString(customerIdString);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid user context");
        }

        OrderHistoryResponse response = orderService.getOrderHistorySummary(
                currentCustomerId, page, pageSize, status, fromDate, toDate);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailResponse> getOrderDetail(@PathVariable UUID id) {

        // String customerIdString =
        // SecurityContextHolder.getContext().getAuthentication().getName();
        // UUID currentCustomerId = UUID.fromString(customerIdString);
        UUID currentCustomerId = UUID.fromString("bff27635-585f-471f-ae63-0ccc64536b6d");
        OrderDetailResponse response = orderService.getOrderDetail(id, currentCustomerId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/list")
    public ResponseEntity<OrderListResponse> getOrderList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        UUID currentManagerFranchiseId = UUID.fromString("f0000000-0000-0000-0000-000000000001");

        OrderListResponse response = orderService.getOrderListForManager(
                currentManagerFranchiseId, page, pageSize, status, fromDate, toDate);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{orderId}/items/{itemId}/cancel")
    public ResponseEntity<OrderResponse> cancelProduct(
            @PathVariable UUID orderId,
            @PathVariable UUID itemId,
            @RequestParam(required = false) String reason) {

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        CancelProductRequest request = new CancelProductRequest();
        request.setOrderId(orderId);
        request.setOrderItemId(itemId);
        request.setReason(reason);

        OrderResponse response = orderService.cancelProduct(request, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderId}/status")
    public ResponseEntity<OrderStatusResponse> getOrderStatus(@PathVariable UUID orderId) {
        OrderStatusResponse response = orderService.getOrderStatus(orderId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable UUID id,
            @RequestBody CancelOrderRequest request) {

        UUID currentCustomerId = UUID.fromString("bff27635-585f-471f-ae63-0ccc64536b6d");

        OrderResponse response = orderService.cancelOrder(id, request, currentCustomerId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/payment-callback")
    public ResponseEntity<OrderResponse> paymentCallback(
            @PathVariable UUID id,
            @RequestBody PaymentCallbackRequest request) {

        OrderResponse response = orderService.processPaymentCallback(id, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable UUID orderId,
            @Valid @RequestBody OrderUpdateStatusRequest request) {

        String mockStaffId = "staff_kitchen_01";

        OrderResponse response = orderService.updateOrderStatus(orderId, request, mockStaffId);
        return ResponseEntity.ok(response);
    }
}