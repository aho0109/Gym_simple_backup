package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.request.CreateOrderRequest;
import com.matsuzaka.gs_backend.dto_vo.response.OrderResponse;
import com.matsuzaka.gs_backend.ecpay.EcpayService;
import com.matsuzaka.gs_backend.model.entity.*;
import com.matsuzaka.gs_backend.model.mapper.TicketOrderMapper;
import com.matsuzaka.gs_backend.model.repository.*;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.TicketOrderService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class TicketOrderServiceImpl implements TicketOrderService {

    private final TicketOrderRepository ticketOrderRepository;
    private final TicketPlanRepository ticketPlanRepository;
    private final PurchasedTicketRepository purchasedTicketRepository;
    private final PointAccountRepository pointAccountRepository; // 新增
    private final PointLogRepository pointLogRepository;         // 新增
    private final PaymentRepository paymentRepository;           // 新增
    private final AuthService authService;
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
        // 0. 如果有用點數折抵，才會建立 PointLog，所以先預設為 null
        PointLog pointLog = null;
        int pointRedeemed = createOrderRequest.getPointRedeemed();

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
        //    如果請求中有要求折抵點數，一連串驗證後扣除，並將 usePintRedeem 設為 true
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
            pointLog = PointLog.createRedeemLog(
                    pointAccount,
                    pointRedeemedBig,
                    plan.getTitle()
            );
            // 注意：pointLog 的 relatedTicketOrder 仍為 null，待訂單儲存後若有需要可回頭更新，
            // 或是依賴 Payment 回調時再做最終確認。
            // 這裡為了效能，通常只要 pointLog 本身足夠清楚 (description, time, account) 即可查帳。
            // pointLog.setRelatedTicketOrder(...) // 訂單還沒 save，稍後更新 ID

            // 暫存 pointLog，等 order 產生後再關聯再 save，所以這裡先不存
            // pointLogRepository.save(pointLog);
        }

        try {
            // 5. 建立訂單 (使用 Entity 靜態工廠方法)
            TicketOrder order = TicketOrder.create(memberRef, plan, pointRedeemed);

            // =================================================================
            // 6. 儲存訂單
            // 🔒 併發鎖定 (Concurrency Lock)
            // 職責：寫入 DB，若觸發 uk_member_facility_pending 則拋出異常
            // =================================================================
            TicketOrder savedOrder = ticketOrderRepository.save(order);
            // 立即关联并保存 pointLog
            if (pointRedeemed > 0) {
                pointLog.setRelatedTicketOrder(savedOrder);
                pointLogRepository.save(pointLog);
            }

            // 7. 建立 Payment 實體
            Payment payment = new Payment();
            payment.setTicketOrder(savedOrder);

            if (savedOrder.getFinalAmount() == 0) {
                payment.setMethod(Payment.Method.POINT_ONLY);
            } else {
                payment.setMethod(Payment.Method.ECPAY_CREDIT);
            }

            payment.setAmount(savedOrder.getFinalAmount());
            String tradeNo = savedOrder.getId() + "T" + System.currentTimeMillis();
            payment.setMerchantTradeNo(tradeNo);
            payment.setStatus(Payment.Status.PENDING);

            paymentRepository.save(payment);

            // 8. 產生回應 (使用 MapStruct)
            OrderResponse response = ticketOrderMapper.toResponse(savedOrder);

            // 9. 產生綠界支付 HTML/Form
            if (savedOrder.getFinalAmount() > 0) {
                String paymentHtml = ecpayService.buildPaymentForm(savedOrder, payment);
                response.setPaymentUrl(paymentHtml);
            } else {
                response.setPaymentUrl("/api/v1/payments/confirm-zero/" + savedOrder.getId());
            }

            return response;

        } catch (DataIntegrityViolationException e) {
            // 這代表在極短時間內，有另一個 Thread 已經先 INSERT 成功了
            throw new RuntimeException("您已有一筆待付款訂單，請勿重複操作。");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(Long memberId, Pageable pageable) {
        Page<TicketOrder> orders = ticketOrderRepository.findByMemberIdOrderByCreatedTimeDesc(memberId, pageable);
        return orders.map(ticketOrderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrdersList(Long memberId) {
        List<TicketOrder> orders = ticketOrderRepository.findByMemberIdOrderByCreatedTimeDesc(memberId);
        return orders.stream()
                .map(ticketOrderMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrdersByStatus(Long memberId, String status) {
        TicketOrder.Status orderStatus = TicketOrder.Status.valueOf(status.toUpperCase());
        List<TicketOrder> orders = ticketOrderRepository.findByMemberIdAndStatusOrderByCreatedTimeDesc(memberId, orderStatus);
        return orders.stream()
                .map(ticketOrderMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderDetail(Long orderId, Long memberId) {
        TicketOrder order = ticketOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("訂單不存在"));

        // 驗證訂單所有權
        if (!order.getMember().getId().equals(memberId)) {
            throw new RuntimeException("無權查看此訂單");
        }

        return ticketOrderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long memberId) {
        TicketOrder order = ticketOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("訂單不存在"));

        // 驗證訂單所有權
        if (!order.getMember().getId().equals(memberId)) {
            throw new RuntimeException("無權操作此訂單");
        }

        // 只能取消 PENDING 狀態的訂單
        if (order.getStatus() != TicketOrder.Status.PENDING) {
            throw new RuntimeException("只能取消待付款的訂單");
        }

        // 檢查訂單是否已過期
        if (order.getExpireTime().isBefore(java.time.LocalDateTime.now())) {
            throw new RuntimeException("訂單已過期");
        }

        // 更新訂單狀態為 CANCELLED
        order.setStatus(TicketOrder.Status.CANCELLED);
        ticketOrderRepository.save(order);

        // 如果有折抵點數，需要退還
        if (order.getPointRedeemed() > 0) {
            PointAccount pointAccount = pointAccountRepository.findByMemberId(memberId)
                    .orElseThrow(() -> new RuntimeException("點數帳戶不存在"));

            BigDecimal refundAmount = new BigDecimal(order.getPointRedeemed());
            pointAccount.setBalance(pointAccount.getBalance().add(refundAmount));
            pointAccountRepository.save(pointAccount);

            // 建立點數退還記錄
            PointLog refundLog = new PointLog();
            refundLog.setId(java.util.UUID.randomUUID().toString());
            refundLog.setPointAccount(pointAccount);
            refundLog.setType(PointLog.Type.SYSTEM_ADJUSTMENT);
            refundLog.setAmount(refundAmount);
            refundLog.setBalanceAfter(pointAccount.getBalance());
            refundLog.setDescription("取消訂單退還點數：訂單 #" + orderId);
            refundLog.setRelatedTicketOrder(order);
            refundLog.setStatus(PointLog.Status.COMPLETED);
            pointLogRepository.save(refundLog);
        }
    }

    // --- Private Helper Methods ---

    // 點數回饋計算(已移到 TicketOrder Entity 的 create 方法中)
    private BigDecimal calculatePointReward(int origPrice, BigDecimal rewardRate) {
        BigDecimal price = BigDecimal.valueOf(origPrice);
        return price.multiply(rewardRate).setScale(1, BigDecimal.ROUND_DOWN);
    }
}

