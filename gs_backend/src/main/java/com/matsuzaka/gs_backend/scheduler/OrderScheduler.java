package com.matsuzaka.gs_backend.scheduler;

import com.matsuzaka.gs_backend.model.entity.PointAccount;
import com.matsuzaka.gs_backend.model.entity.PointLog;
import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import com.matsuzaka.gs_backend.model.repository.PointAccountRepository;
import com.matsuzaka.gs_backend.model.repository.PointLogRepository;
import com.matsuzaka.gs_backend.model.repository.TicketOrderRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 訂單排程器
 * 負責處理過期訂單的自動取消和點數退還
 */
@Component
public class OrderScheduler {

    private final TicketOrderRepository ticketOrderRepository;
    private final PointAccountRepository pointAccountRepository;
    private final PointLogRepository pointLogRepository;

    public OrderScheduler(
            TicketOrderRepository ticketOrderRepository,
            PointAccountRepository pointAccountRepository,
            PointLogRepository pointLogRepository) {
        this.ticketOrderRepository = ticketOrderRepository;
        this.pointAccountRepository = pointAccountRepository;
        this.pointLogRepository = pointLogRepository;
    }

    /**
     * 每分鐘執行一次，取消過期的 PENDING 訂單
     * cron 表達式：秒 分 時 日 月 週
     * "0 * * * * ?" 表示每分鐘的第 0 秒執行
     */
    @Scheduled(cron = "0 * * * * ?")
    @Transactional
    public void cancelExpiredOrders() {
        LocalDateTime now = LocalDateTime.now();

        // 查詢所有過期且仍為 PENDING 狀態的訂單
        List<TicketOrder> expiredOrders = ticketOrderRepository
                .findByStatusAndExpireTimeBefore(TicketOrder.Status.PENDING, now);

        if (expiredOrders.isEmpty()) {
            return;
        }

        System.out.println("⏰ 訂單排程器啟動：發現 " + expiredOrders.size() + " 筆過期訂單");

        for (TicketOrder order : expiredOrders) {
            try {
                processExpiredOrder(order);
            } catch (Exception e) {
                System.err.println("❌ 處理過期訂單失敗：訂單 #" + order.getId());
                System.err.println("   錯誤：" + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("✅ 訂單排程器完成：處理了 " + expiredOrders.size() + " 筆訂單");
    }

    /**
     * 處理單筆過期訂單
     */
    private void processExpiredOrder(TicketOrder order) {
        System.out.println("🔄 處理過期訂單 #" + order.getId());

        // 1. 更新訂單狀態為 CANCELLED
        order.setStatus(TicketOrder.Status.CANCELLED);
        ticketOrderRepository.save(order);

        // 2. 如果有使用點數折抵，需要退還點數
        if (order.getPointRedeemed() > 0) {
            refundPoints(order);
        }

        System.out.println("✅ 訂單 #" + order.getId() + " 已取消");
    }

    /**
     * 退還點數
     */
    private void refundPoints(TicketOrder order) {
        System.out.println("💰 退還點數：訂單 #" + order.getId() + "，金額：" + order.getPointRedeemed());

        // 查詢點數帳戶
        PointAccount pointAccount = pointAccountRepository
                .findByMemberId(order.getMember().getId())
                .orElseThrow(() -> new RuntimeException("點數帳戶不存在"));

        // 增加餘額
        BigDecimal refundAmount = new BigDecimal(order.getPointRedeemed());
        BigDecimal newBalance = pointAccount.getBalance().add(refundAmount);
        pointAccount.setBalance(newBalance);
        pointAccountRepository.save(pointAccount);

        // 建立點數異動記錄
        PointLog pointLog = new PointLog();
        pointLog.setId(UUID.randomUUID().toString());
        pointLog.setPointAccount(pointAccount);
        pointLog.setType(PointLog.Type.SYSTEM_ADJUSTMENT);
        pointLog.setAmount(refundAmount);
        pointLog.setBalanceAfter(newBalance);
        pointLog.setDescription("訂單過期自動退還點數：訂單 #" + order.getId());
        pointLog.setRelatedTicketOrder(order);
        pointLog.setStatus(PointLog.Status.COMPLETED);
        pointLogRepository.save(pointLog);

        System.out.println("✅ 點數退還完成：+" + refundAmount + " 點");
    }
}

