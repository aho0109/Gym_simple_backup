package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto.request.CreateOrderRequest;
import com.matsuzaka.gs_backend.dto.response.OrderResponse;
import com.matsuzaka.gs_backend.model.entity.*;
import com.matsuzaka.gs_backend.model.mapper.TicketOrderMapper;
import com.matsuzaka.gs_backend.model.repository.*;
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
import java.util.UUID;

@Service
public class TicketOrderServiceImpl implements TicketOrderService {

    private final TicketOrderRepository ticketOrderRepository;
    private final TicketPlanRepository ticketPlanRepository;
    private final PurchasedTicketRepository purchasedTicketRepository;
    private final PointAccountRepository pointAccountRepository; // 新增
    private final PointLogRepository pointLogRepository;         // 新增
    private final PaymentRepository paymentRepository;           // 新增
    private final AuthService authService
    private final EcpayService ecpayService; // 綠界工具
    private final TicketOrderMapper ticketOrderMapper; // MapStruct

    // 建構子注入
    public TicketOrderServiceImpl(
            TicketOrderRepository ticketOrderRepository,
            TicketPlanRepository ticketPlanRepository,
            PurchasedTicketRepository purchasedTicketRepository,
            PointAccountRepository pointAccountRepository,
            PointLogRepository pointLogRepository,
            PaymentRepository paymentRepository,
            AuthService authService, EcpayService ecpayService, TicketOrderMapper ticketOrderMapper) {
        this.ticketOrderRepository = ticketOrderRepository;
        this.ticketPlanRepository = ticketPlanRepository;
        this.purchasedTicketRepository = purchasedTicketRepository;
        this.pointAccountRepository = pointAccountRepository;
        this.pointLogRepository = pointLogRepository;
        this.paymentRepository = paymentRepository;
        this.authService = authService;
        this.ecpayService = ecpayService;
        this.ticketOrderMapper = ticketOrderMapper;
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


    /** 建立訂單流程
     * 1. 驗證方案有效性
     * 2. 業務規則檢查 (Business Check)
     * 3. 資料快照 (Snapshotting)
     * 4. 併發鎖定 (Concurrency Lock)
     */
    /** TODO: 在 Controller 的方法參數前加上 @Valid：*/
    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest createOrderRequest) {
        // 1. 取得當前會員 (使用 Reference 節省資源，因為我們下面會另外查 PointAccount)
        Member memberRef = authService.getCurrentMemberReference();
        Long memberId = memberRef.getId(); // 假設 MyUDImpl 提供了 ID

        // 2. 查詢並驗證方案 (TicketPlan)
        TicketPlan plan = ticketPlanRepository.findById(createOrderRequest.getTicketPlanId())
                .orElseThrow(() -> new RuntimeException("方案不存在"));
        //    檢查方案狀態
        if (plan.getStatus() != TicketPlan.Status.ACTIVE) {
            throw new RuntimeException("此方案已下架");
        }

        // =================================================================
        // 3. 業務規則檢查 (Business Check)
        // 職責：確保會員沒有「有效」或「請假中」的票券
        // =================================================================
        List<PurchasedTicket.Status> blockingStatuses = Arrays.asList(
                PurchasedTicket.Status.ACTIVE,
                PurchasedTicket.Status.INACTIVE
        );
        boolean hasBlockingTicket = purchasedTicketRepository.existsByMemberAndFacilityAndStatusIn(
                memberRef,
                plan.getFacility(),
                blockingStatuses
        );

        if (hasBlockingTicket) {
            throw new RuntimeException("您在此場域已有有效票券，無需重複購買。");
        }

        // 4. 點數折抵邏輯 (使用悲觀鎖防止超扣)
        int pointRedeemed = createOrderRequest.getPointRedeemed();
        //    如果請求中有要求折抵點數
        if (pointRedeemed > 0) {
            // 🔒 悲觀鎖定點數帳戶
            PointAccount pointAccount = pointAccountRepository.findByMemberIdForUpdate(memberId)
                    .orElseThrow(() -> new RuntimeException("點數帳戶不存在"));
            // 檢查餘額
            if (pointAccount.getBalance().intValue() < createOrderRequest.getPointRedeemed()) {
                throw new RuntimeException("點數餘額不足");
            }
            // 確保折抵點數不超過方案原價
            if (pointRedeemed > plan.getPrice()) {
                throw new RuntimeException("折抵點數不可超過商品原價");
            }

            // 扣除點數 (更新餘額)，注意：這裡是 BigDecimal 計算
            BigDecimal pointRedeemedBig = new BigDecimal(pointRedeemed);
            pointAccount.setBalance(pointAccount.getBalance().subtract(pointRedeemedBig));
            pointAccountRepository.save(pointAccount);

            // ⭐ 使用靜態工廠方法建立 PointLog (更簡潔、更安全)
            PointLog pointLog = PointLog.createRedeemLog(
                    pointAccount,
                    pointRedeemedBig,
                    plan.getTitle()
            );
            pointLogRepository.save(pointLog);

            // 注意：pointLog 的 relatedTicketOrder 仍為 null，待訂單儲存後若有需要可回頭更新，
            // 或是依賴 Payment 回調時再做最終確認。
            // 這裡為了效能，通常只要 pointLog 本身足夠清楚 (description, time, account) 即可查帳。
            // pointLog.setRelatedTicketOrder(...) // 訂單還沒 save，稍後更新 ID

            // 暫存 pointLog，等 order 產生後再關聯並 save
            pointLogRepository.save(pointLog);
        }

        try {
            // 5. 建立訂單 (使用 Entity 靜態工廠方法)
            TicketOrder order = TicketOrder.create(memberRef, plan, pointRedeemed);

            // =================================================================
            // 6. 🔒 併發鎖定 (Concurrency Lock)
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