package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.request.CreateOrderRequest;
import com.matsuzaka.gs_backend.dto_vo.response.OrderResponse;
import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import java.util.List;
import java.util.Optional;

public interface TicketOrderService {
    List<TicketOrder> findAll();
    Optional<TicketOrder> findById(Long id);
    TicketOrder save(TicketOrder ticketOrder);
    void deleteById(Long id);

    /**
     * 建立訂單 (核心邏輯：含業務檢查 + 併發鎖)
     */
    OrderResponse createOrder(CreateOrderRequest request);

    // 未來擴充：cancelOrder, getMyOrders...
}
