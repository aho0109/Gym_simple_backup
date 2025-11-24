package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto.request.CreateOrderRequest;
import com.matsuzaka.gs_backend.dto.response.OrderResponse;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import com.matsuzaka.gs_backend.model.repository.PurchasedTicketRepository;
import com.matsuzaka.gs_backend.model.repository.TicketOrderRepository;
import com.matsuzaka.gs_backend.model.repository.TicketPlanRepository;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.TicketOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class TicketOrderServiceImpl implements TicketOrderService {

    private final TicketOrderRepository ticketOrderRepository;
    private final TicketPlanRepository ticketPlanRepository;
    private final PurchasedTicketRepository purchasedTicketRepository;
    private final AuthService authService;

    public TicketOrderServiceImpl(TicketOrderRepository ticketOrderRepository,
                                  TicketPlanRepository ticketPlanRepository,
                                  PurchasedTicketRepository purchasedTicketRepository,
                                  AuthService authService) {
        this.ticketOrderRepository = ticketOrderRepository;
        this.ticketPlanRepository = ticketPlanRepository;
        this.purchasedTicketRepository = purchasedTicketRepository;
        this.authService = authService;
    }

    @Override
    public List<TicketOrder> findAll() {
        return ticketOrderRepository.findAll();
    }

    @Override
    public Optional<TicketOrder> findById(Long id) {
        return ticketOrderRepository.findById(id);
    }

    @Override
    public TicketOrder save(TicketOrder ticketOrder) {
        return ticketOrderRepository.save(ticketOrder);
    }

    @Override
    public void deleteById(Long id) {
        ticketOrderRepository.deleteById(id);
    }


    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        // 0. 獲取當前使用者
        Member member = authService.getCurrentMember();

        // 1. 查詢並驗證方案 (TicketPlan)
        TicketPlan plan = ticketPlanRepository.findById(request.getTicketPlanId())
                .orElseThrow(() -> new RuntimeException("方案不存在"));

        // 檢查方案狀態
        if (plan.getStatus() != TicketPlan.Status.ACTIVE) {
            throw new RuntimeException("此方案已下架");
        }

        // =================================================================
        // 🛡️ 業務規則檢查 (Business Check)
        // 職責：確保會員沒有「有效」或「請假中」的票券
        // =================================================================
        List<PurchasedTicket.Status> blockingStatuses = Arrays.asList(
                PurchasedTicket.Status.ACTIVE,
                PurchasedTicket.Status.INACTIVE
        );
        boolean hasBlockingTicket = purchasedTicketRepository.existsByMemberAndFacilityAndStatusIn(
                member,
                plan.getFacility(),
                blockingStatuses
        );

        if (hasBlockingTicket) {
            throw new RuntimeException("您在此場域已有有效票券，無需重複購買。");
        }

        try {
            // =================================================================
            // 📸 資料快照 (Snapshotting) - 關鍵步驟
            // 職責：將 TicketPlan (模板) 的數據複製到 TicketOrder (歷史紀錄)
            // 即使未來 Plan 漲價或修改回饋率，這張 Order 的數據永遠不會變
            // =================================================================
            TicketOrder order = new TicketOrder();

            order.setMember(member);
            order.setTicketPlan(plan); // 僅關聯 ID，方便追溯來源
            order.setFacility(plan.getFacility()); // 🚨 關鍵：為了觸發 UNIQUE KEY 檢查

            // --- 價格，比率 快照 ---
            order.setOriginPrice(plan.getPrice());
            order.setRewardRate(plan.getRewardRate());
            order.setOriginalRewardRateValue(plan.getRewardRate().getValue());

            // --- 計算初始金額 ---
            /* TODO:處理點數折抵 */
            // 折抵的點數（取整數部分使用，剩餘小數點留在 balance）
            // int pointRedeemed = request.getPointRedeemed() != null ? request.getPointRedeemed() : 0;
            order.setPointRedeemed(0);
            order.setFinalAmount(plan.getPrice() /*- pointRedeemed*/);

            // --- 計算預期回饋點數 ---
            // point_reward DECIMAL(10,1)
            // logic: original_price * reward_rate.value
            // 注意：這裡是用 BigDecimal 運算
            order.setPointReward(
                    calculatePointReward(
                            plan.getPrice(), // 原價
                            plan.getRewardRate().getValue() // 回饋率
                    )
            );

            // --- 狀態設定 ---
            order.setStatus(TicketOrder.Status.PENDING);
            // order.isPending 由 DB Virtual Column 自動處理

            // --- 設定過期時間 ---
            order.setExpireTime(LocalDateTime.now().plusMinutes(15));


            // =================================================================
            // 🔒 併發鎖定 (Concurrency Lock)
            // 職責：寫入 DB，若觸發 uk_member_facility_pending 則拋出異常
            // =================================================================
            TicketOrder savedOrder = ticketOrderRepository.save(order);

            // 回傳
            return new OrderResponse(
                    savedOrder.getId(),
                    savedOrder.getFinalAmount(),
                    savedOrder.getStatus().name(),
                    savedOrder.getExpireTime(),
                    "https://payment.ecpay.com.tw/checkout/" + savedOrder.getId() // 模擬
            );

        } catch (DataIntegrityViolationException e) {
            // 這代表在極短時間內，有另一個 Thread 已經先 INSERT 成功了
            throw new RuntimeException("您已有一筆待付款訂單，請勿重複操作。");
        }
    }

    // --- Private Helper Methods ---

    // 點數回饋計算
    private BigDecimal calculatePointReward(int origPrice, BigDecimal rewardRate) {
        BigDecimal price = BigDecimal.valueOf(origPrice);
        return price.multiply(rewardRate).setScale(1, BigDecimal.ROUND_DOWN);
    }
}