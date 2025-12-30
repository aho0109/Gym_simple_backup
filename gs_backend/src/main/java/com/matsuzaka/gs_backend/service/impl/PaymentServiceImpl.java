package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.ecpay.EcpayService;
import com.matsuzaka.gs_backend.model.entity.*;
import com.matsuzaka.gs_backend.model.repository.*;
import com.matsuzaka.gs_backend.service.PaymentService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final TicketOrderRepository ticketOrderRepository;
    private final PurchasedTicketRepository purchasedTicketRepository;
    private final PaymentRepository paymentRepository;
    private final PointAccountRepository pointAccountRepository;
    private final PointLogRepository pointLogRepository;
    private final EcpayService ecpayService;

    public PaymentServiceImpl(
            TicketOrderRepository ticketOrderRepository,
            PurchasedTicketRepository purchasedTicketRepository,
            PaymentRepository paymentRepository,
            PointAccountRepository pointAccountRepository,
            PointLogRepository pointLogRepository,
            EcpayService ecpayService) {
        this.ticketOrderRepository = ticketOrderRepository;
        this.purchasedTicketRepository = purchasedTicketRepository;
        this.paymentRepository = paymentRepository;
        this.pointAccountRepository = pointAccountRepository;
        this.pointLogRepository = pointLogRepository;
        this.ecpayService = ecpayService;
    }

    @Override
    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return paymentRepository.findById(id);
    }

    @Override
    public Payment save(Payment payment) {
        return paymentRepository.save(payment);
    }

    @Override
    public void deleteById(Long id) {
        paymentRepository.deleteById(id);
    }

    @Override
    @Transactional
    public String processCallback(Map<String, String> params) {
        System.out.println("========================================");
        System.out.println("🔧 開始處理綠界回調");
        System.out.println("========================================");

        // 1. 驗證簽章
        System.out.println("🔐 驗證簽章中...");
        if (!ecpayService.verifyCheckMacValue(params)) {
            System.err.println("❌ 簽章驗證失敗！");
            System.err.println("📋 參數：" + params);
            // 如果簽章不符，這是嚴重安全問題，應記錄 Log 並回傳錯誤
            // Log.error("CheckMacValue verification failed: " + params);
            return "0|SignatureVerificationFailed";
        }
        System.out.println("✅ 簽章驗證通過");

        // 2. 解析參數
        String merchantTradeNo = params.get("MerchantTradeNo");
        String rtnCode = params.get("RtnCode"); // 1 代表成功
        String tradeDateStr = params.get("TradeDate"); // 付款時間 (yyyy/MM/dd HH:mm:ss)

        System.out.println("📝 交易編號：" + merchantTradeNo);
        System.out.println("📝 回傳碼：" + rtnCode);
        System.out.println("📝 交易時間：" + tradeDateStr);

        // 解析出 Order ID (假設我們產生的編號格式是 "{OrderId}T{Timestamp}")
        Long orderId = parseOrderIdFromTradeNo(merchantTradeNo);
        System.out.println("📝 訂單 ID：" + orderId);

        // 3. 查詢訂單 (使用悲觀鎖防止並發回調是好習慣，但這裡用一般查詢 + 狀態檢查也可以)
        TicketOrder order = ticketOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        System.out.println("📋 訂單狀態：" + order.getStatus());

        // 4. ⭐ 冪等性檢查 (Idempotency Check)
        if (order.getStatus() == TicketOrder.Status.PAID) {
            System.out.println("⚠️ 訂單已處理過（狀態為 PAID），跳過重複處理");
            return "1|OK";
        }

        // 5. 處理失敗情況
        if (!"1".equals(rtnCode)) {
            System.out.println("❌ 付款失敗，回傳碼：" + rtnCode);
            // 標記失敗
            order.setStatus(TicketOrder.Status.CANCELLED);
            // 這裡還需要更新 Payment 表
            ticketOrderRepository.save(order);
            return "1|OK"; // 回傳 OK 告訴綠界我們收到了
        }

        // =============================================================
        // 6. 處理付款成功
        // =============================================================
        System.out.println("✅ 付款成功！開始處理訂單...");

        // 6.1 更新訂單狀態 -> PAID
        order.setStatus(TicketOrder.Status.PAID);
        ticketOrderRepository.save(order);
        System.out.println("✅ 訂單狀態已更新為 PAID");

        // 6.2 更新 Payment 記錄
        Payment payment = paymentRepository.findByMerchantTradeNo(merchantTradeNo)
                .orElse(null);

        if (payment != null) {
            payment.setStatus(Payment.Status.SUCCESS);
            payment.setPaymentTime(parseEcpayDate(tradeDateStr));
            payment.setTradeNo(params.get("TradeNo")); // 綠界交易編號
            paymentRepository.save(payment);
            System.out.println("✅ Payment 記錄已更新");
        } else {
            System.out.println("⚠️ 找不到 Payment 記錄");
        }

        // 6.3 ⭐ 產生票券 (PurchasedTicket)
        LocalDateTime paymentTime = (payment != null && payment.getPaymentTime() != null)
                ? payment.getPaymentTime()
                : LocalDateTime.now();

        PurchasedTicket ticket = PurchasedTicket.createActive(order, paymentTime);
        purchasedTicketRepository.save(ticket);
        System.out.println("✅ 票券已生成，ID：" + ticket.getId());

        // 6.4 ⭐ 發放購買回饋點數
        if (order.getPointReward().compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("🎁 開始發放購買回饋點數...");
            issuePointReward(order);
        }

        System.out.println("========================================");
        System.out.println("✅ 綠界回調處理完成！");
        System.out.println("========================================");
        return "1|OK";
    }

    /**
     * 發放購買回饋點數
     */
    private void issuePointReward(TicketOrder order) {
        System.out.println("🎁 開始發放購買回饋點數：訂單 #" + order.getId());

        // 查詢點數帳戶
        PointAccount pointAccount = pointAccountRepository.findByMemberId(order.getMember().getId())
                .orElseThrow(() -> new RuntimeException("點數帳戶不存在"));

        // 增加餘額
        BigDecimal newBalance = pointAccount.getBalance().add(order.getPointReward());
        pointAccount.setBalance(newBalance);
        pointAccountRepository.save(pointAccount);

        // 建立點數異動記錄
        PointLog pointLog = new PointLog();
        pointLog.setId(UUID.randomUUID().toString());
        pointLog.setPointAccount(pointAccount);
        pointLog.setType(PointLog.Type.REWARD_PURCHASE);
        pointLog.setAmount(order.getPointReward());
        pointLog.setBalanceAfter(newBalance);
        pointLog.setDescription("購買票券回饋：" + order.getTicketPlan().getTitle());
        pointLog.setRelatedTicketOrder(order);
        pointLog.setStatus(PointLog.Status.COMPLETED);
        pointLogRepository.save(pointLog);

        System.out.println("✅ 購買回饋點數發放成功：+" + order.getPointReward() + " 點");
    }

    @Override
    @Transactional
    public void confirmZeroAmountOrder(Long orderId) {
        System.out.println("💰 處理 0 元訂單確認：訂單 #" + orderId);

        TicketOrder order = ticketOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("訂單不存在"));

        // 驗證
        if (order.getFinalAmount() > 0) {
            throw new RuntimeException("非 0 元訂單，不可直接確認");
        }
        if (order.getStatus() == TicketOrder.Status.PAID) {
            System.out.println("⚠️ 訂單已完成，跳過處理");
            return;
        }

        // 執行與 processCallback 相同的成功邏輯
        order.setStatus(TicketOrder.Status.PAID);
        ticketOrderRepository.save(order);

        // 更新 Payment
        Payment payment = paymentRepository.findByTicketOrderId(orderId)
                .orElse(null);

        if (payment != null) {
            payment.setStatus(Payment.Status.SUCCESS);
            payment.setPaymentTime(LocalDateTime.now());
            paymentRepository.save(payment);
        }

        // 產生票券
        PurchasedTicket ticket = PurchasedTicket.createActive(order, LocalDateTime.now());
        purchasedTicketRepository.save(ticket);

        // 發放購買回饋點數
        if (order.getPointReward().compareTo(BigDecimal.ZERO) > 0) {
            issuePointReward(order);
        }

        System.out.println("✅ 0 元訂單處理完成");
    }

    @Override
    @Transactional
    public void manualCompleteOrder(Long orderId) {
        System.out.println("========================================");
        System.out.println("🧪 手動完成訂單：訂單 #" + orderId);
        System.out.println("========================================");

        TicketOrder order = ticketOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("訂單不存在"));

        System.out.println("📋 當前訂單狀態：" + order.getStatus());

        // 冪等性檢查
        if (order.getStatus() == TicketOrder.Status.PAID) {
            System.out.println("⚠️ 訂單已完成，跳過處理");
            return;
        }

        // 更新訂單狀態
        order.setStatus(TicketOrder.Status.PAID);
        ticketOrderRepository.save(order);
        System.out.println("✅ 訂單狀態已更新為 PAID");

        // 更新 Payment
        Payment payment = paymentRepository.findByTicketOrderId(orderId).orElse(null);
        if (payment != null) {
            payment.setStatus(Payment.Status.SUCCESS);
            payment.setPaymentTime(LocalDateTime.now());
            paymentRepository.save(payment);
            System.out.println("✅ Payment 記錄已更新");
        }

        // 產生票券
        PurchasedTicket ticket = PurchasedTicket.createActive(order, LocalDateTime.now());
        purchasedTicketRepository.save(ticket);
        System.out.println("✅ 票券已生成，ID：" + ticket.getId());

        // 發放購買回饋點數
        if (order.getPointReward().compareTo(BigDecimal.ZERO) > 0) {
            issuePointReward(order);
        }

        System.out.println("========================================");
        System.out.println("✅ 訂單手動完成處理結束");
        System.out.println("========================================");
    }

    // --- 私有工具方法 ---

    /**
     * 從 MerchantTradeNo 中解析出 Order ID
     * 假設格式為 "{OrderId}T{Timestamp}"
     */
    private Long parseOrderIdFromTradeNo(String tradeNo) {
        // tradeNo 格式: 123T167888999
        try {
            String idPart = tradeNo.split("T")[0];
            return Long.parseLong(idPart);
        } catch (Exception e) {
            throw new RuntimeException("Invalid MerchantTradeNo format: " + tradeNo);
        }
    }

    /**
     * 解析綠界的日期字串為 LocalDateTime
     */
    private LocalDateTime parseEcpayDate(String dateStr) {
        if (dateStr == null) return LocalDateTime.now();
        try {
            return LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"));
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }
}
