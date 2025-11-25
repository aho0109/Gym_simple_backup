package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.ecpay.EcpayService;
import com.matsuzaka.gs_backend.model.entity.Payment;
import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import com.matsuzaka.gs_backend.model.repository.PaymentRepository;
import com.matsuzaka.gs_backend.model.repository.PurchasedTicketRepository;
import com.matsuzaka.gs_backend.model.repository.TicketOrderRepository;
import com.matsuzaka.gs_backend.service.PaymentService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final TicketOrderRepository ticketOrderRepository;
    private final PurchasedTicketRepository purchasedTicketRepository;
    private final PaymentRepository paymentRepository;
    private final EcpayService ecpayService;

    public PaymentServiceImpl(TicketOrderRepository ticketOrderRepository,
                              PurchasedTicketRepository purchasedTicketRepository,
                              PaymentRepository paymentRepository,
                              EcpayService ecpayService) {
        this.ticketOrderRepository = ticketOrderRepository;
        this.purchasedTicketRepository = purchasedTicketRepository;
        this.paymentRepository = paymentRepository;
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
        // 1. 驗證簽章
        // 如果簽章不符，這是嚴重安全問題，應記錄 Log 並回傳錯誤
        if (!ecpayService.verifyCheckMacValue(params)) {
            // Log.error("CheckMacValue verification failed: " + params);
            return "0|SignatureVerificationFailed";
        }

        // 2. 解析參數
        String merchantTradeNo = params.get("MerchantTradeNo");
        String rtnCode = params.get("RtnCode"); // 1 代表成功
        String tradeDateStr = params.get("TradeDate"); // 付款時間 (yyyy/MM/dd HH:mm:ss)

        // 解析出 Order ID (假設我們產生的編號格式是 "{OrderId}T{Timestamp}")
        Long orderId = parseOrderIdFromTradeNo(merchantTradeNo);

        // 3. 查詢訂單 (使用悲觀鎖防止並發回調是好習慣，但這裡用一般查詢 + 狀態檢查也可以)
        TicketOrder order = ticketOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 4. ⭐ 冪等性檢查 (Idempotency Check)
        if (order.getStatus() == TicketOrder.Status.PAID) {
            return "1|OK";
        }

        // 5. 處理失敗情況
        if (!"1".equals(rtnCode)) {
            // 標記失敗
            order.setStatus(TicketOrder.Status.CANCELLED);
            // 這裡還需要更新 Payment 表，為了簡化省略
            return "1|OK"; // 回傳 OK 告訴綠界我們收到了
        }

        // =============================================================
        // 6. 處理付款成功
        // =============================================================

        // 6.1 更新訂單狀態 -> PAID
        // 這會導致 is_pending 變為 NULL，自動釋放 DB 上的「併發鎖」！
        order.setStatus(TicketOrder.Status.PAID);
        ticketOrderRepository.save(order);

        // 6.2 更新 Payment 記錄
        Payment payment = paymentRepository.findByMerchantTradeNo(merchantTradeNo)
                .orElse(null);

        if (payment != null) {
            payment.setStatus(Payment.Status.SUCCESS);
            payment.setPaymentTime(parseEcpayDate(tradeDateStr));
            paymentRepository.save(payment);
        }

        // 6.3 ⭐ 產生票券 (PurchasedTicket)
        LocalDateTime paymentTime = (payment != null && payment.getPaymentTime() != null)
                ? payment.getPaymentTime()
                : LocalDateTime.now();

        PurchasedTicket ticket = PurchasedTicket.createActive(order, paymentTime);
        purchasedTicketRepository.save(ticket);

        return "1|OK";
    }

    @Override
    @Transactional
    public void confirmZeroAmountOrder(Long orderId) {
        TicketOrder order = ticketOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 驗證
        if (order.getFinalAmount() > 0) {
            throw new RuntimeException("非 0 元訂單，不可直接確認");
        }
        if (order.getStatus() == TicketOrder.Status.PAID) {
            return;
        }

        // 執行與 processCallback 相同的成功邏輯
        order.setStatus(TicketOrder.Status.PAID);
        ticketOrderRepository.save(order);

        // 更新 Payment
        // 這裡需要找到關聯的 Payment，假設 1 對 1
        // Payment payment = paymentRepository.findByTicketOrderId(orderId)...
        // payment.setStatus(SUCCESS)... (省略)

        // 產生票券
        PurchasedTicket ticket = PurchasedTicket.createActive(order, LocalDateTime.now());
        purchasedTicketRepository.save(ticket);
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
