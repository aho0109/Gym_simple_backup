package com.matsuzaka.gs_backend.scheduler;

import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import com.matsuzaka.gs_backend.model.repository.TicketOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Order Scheduler
 * Handle automatic cancellation of expired orders
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderScheduler {

    private final TicketOrderRepository ticketOrderRepository;

    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void cancelExpiredOrders() {
        log.info("Starting order expiration check...");

        LocalDateTime now = LocalDateTime.now();

        // Query all PENDING orders that have expired
        List<TicketOrder> expiredOrders = ticketOrderRepository.findAll().stream()
                .filter(order -> order.getStatus() == TicketOrder.Status.PENDING)
                .filter(order -> order.getExpireTime().isBefore(now))
                .toList();

        if (expiredOrders.isEmpty()) {
            log.info("No expired orders found");
            return;
        }

        // Batch update order status to CANCELLED
        int count = 0;
        for (TicketOrder order : expiredOrders) {
            order.setStatus(TicketOrder.Status.CANCELLED);
            ticketOrderRepository.save(order);
            count++;
            log.debug("Order #{} automatically cancelled (expired at: {})",
                    order.getId(), order.getExpireTime());
        }

        log.info("Order expiration check completed, {} orders cancelled", count);
    }

    /**
     * Optional: Clean up old CANCELLED orders at 02:00 AM daily
     * For database maintenance
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupOldCancelledOrders() {
        log.info("Starting old order cleanup...");

        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        List<TicketOrder> oldOrders = ticketOrderRepository.findAll().stream()
                .filter(order -> order.getStatus() == TicketOrder.Status.CANCELLED)
                .filter(order -> order.getCreatedTime().isBefore(thirtyDaysAgo))
                .toList();

        if (!oldOrders.isEmpty()) {
            // Note: In production, you may need to keep order records for financial audit
            // This is just an example, use with caution
            log.info("Found {} cancelled orders from 30 days ago (not deleting, just logging)",
                    oldOrders.size());
        }

        log.info("Old order cleanup completed");
    }
}

