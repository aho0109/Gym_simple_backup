package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.request.CreateOrderRequest;
import com.matsuzaka.gs_backend.dto_vo.response.OrderResponse;
import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 訂單服務介面
 */
public interface TicketOrderService {

    List<TicketOrder> findAll();

    Optional<TicketOrder> findById(Long id);

    TicketOrder save(TicketOrder ticketOrder);

    void deleteById(Long id);

    /**
     * 建立訂單 (核心邏輯：含業務檢查 + 併發鎖)
     */
    OrderResponse createOrder(CreateOrderRequest request);

    /**
     * 查詢我的訂單（分頁）
     */
    Page<OrderResponse> getMyOrders(Long memberId, Pageable pageable);

    /**
     * 查詢我的訂單（全部）
     */
    List<OrderResponse> getMyOrdersList(Long memberId);

    /**
     * 查詢我特定狀態的訂單
     */
    List<OrderResponse> getMyOrdersByStatus(Long memberId, String status);

    /**
     * 查詢單筆訂單詳情
     */
    OrderResponse getOrderDetail(Long orderId, Long memberId);

    /**
     * 取消訂單（僅限 PENDING 狀態）
     */
    void cancelOrder(Long orderId, Long memberId);
}
