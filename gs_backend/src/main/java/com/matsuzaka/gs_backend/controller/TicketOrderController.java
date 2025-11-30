package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.request.CreateOrderRequest;
import com.matsuzaka.gs_backend.dto_vo.response.OrderResponse;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.TicketOrderService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 訂單控制器
 */
@RestController
@RequestMapping("/api/v1/ticket-orders")
@RequiredArgsConstructor
public class TicketOrderController {

    private final TicketOrderService ticketOrderService;
    private final AuthService authService;

    /**
     * 建立訂單
     */
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = ticketOrderService.createOrder(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 查詢我的訂單（分頁）
     */
    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getMyOrders(
            @PageableDefault(size = 20, sort = "createdTime", direction = Sort.Direction.DESC) Pageable pageable) {

        Long memberId = authService.getCurrentMemberId();
        Page<OrderResponse> orders = ticketOrderService.getMyOrders(memberId, pageable);

        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    /**
     * 查詢我的訂單（全部，可選狀態篩選）
     */
    @GetMapping("/my-orders/list")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrdersList(
            @RequestParam(required = false) String status) {

        Long memberId = authService.getCurrentMemberId();
        List<OrderResponse> orders;

        if (status != null && !status.isBlank()) {
            orders = ticketOrderService.getMyOrdersByStatus(memberId, status);
        } else {
            orders = ticketOrderService.getMyOrdersList(memberId);
        }

        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    /**
     * 查詢單筆訂單詳情
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderDetail(
            @PathVariable Long orderId) {

        Long memberId = authService.getCurrentMemberId();
        OrderResponse order = ticketOrderService.getOrderDetail(orderId, memberId);

        return ResponseEntity.ok(ApiResponse.success(order));
    }

    /**
     * 取消訂單（僅限 PENDING 狀態）
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<String>> cancelOrder(@PathVariable Long orderId) {
        Long memberId = authService.getCurrentMemberId();
        ticketOrderService.cancelOrder(orderId, memberId);
        return ResponseEntity.ok(ApiResponse.success("訂單已取消"));
    }
}
