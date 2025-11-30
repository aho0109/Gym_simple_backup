package com.matsuzaka.gs_backend.scheduler;

import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import com.matsuzaka.gs_backend.model.repository.PurchasedTicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Ticket Scheduler
 * Handle automatic update of expired ticket status
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TicketScheduler {

    private final PurchasedTicketRepository purchasedTicketRepository;

    /**
     * Run daily at 00:01 AM to check and update expired tickets
     * Cron expression: "0 1 0 * * *" = every day at 00:01:00
     */
    @Scheduled(cron = "0 1 0 * * *")
    @Transactional
    public void updateExpiredTickets() {
        log.info("Starting ticket expiration check...");

        LocalDate today = LocalDate.now();

        // Query all ACTIVE or INACTIVE tickets that have expired
        List<PurchasedTicket> expiredTickets = purchasedTicketRepository.findAll().stream()
                .filter(ticket -> ticket.getStatus() == PurchasedTicket.Status.ACTIVE
                               || ticket.getStatus() == PurchasedTicket.Status.INACTIVE)
                .filter(ticket -> ticket.getExpireDate().isBefore(today))
                .toList();

        if (expiredTickets.isEmpty()) {
            log.info("No expired tickets found");
            return;
        }

        // Batch update ticket status to EXPIRED
        int count = 0;
        for (PurchasedTicket ticket : expiredTickets) {
            PurchasedTicket.Status oldStatus = ticket.getStatus();
            ticket.setStatus(PurchasedTicket.Status.EXPIRED);
            purchasedTicketRepository.save(ticket);
            count++;
            log.debug("Ticket #{} automatically expired (expire date: {}, old status: {})",
                    ticket.getId(), ticket.getExpireDate(), oldStatus);
        }

        log.info("Ticket expiration check completed, {} tickets updated to EXPIRED status", count);
    }

    /**
     * Optional: Notify tickets expiring within 7 days at 00:30 AM daily
     * Can be used to send notifications to members
     */
    @Scheduled(cron = "0 30 0 * * *")
    @Transactional(readOnly = true)
    public void notifyExpiringTickets() {
        log.info("Starting expiring tickets check...");

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysLater = today.plusDays(7);

        // Query ACTIVE tickets expiring within 7 days
        List<PurchasedTicket> expiringTickets = purchasedTicketRepository.findAll().stream()
                .filter(ticket -> ticket.getStatus() == PurchasedTicket.Status.ACTIVE)
                .filter(ticket -> !ticket.getExpireDate().isBefore(today))
                .filter(ticket -> !ticket.getExpireDate().isAfter(sevenDaysLater))
                .toList();

        if (expiringTickets.isEmpty()) {
            log.info("No expiring tickets found");
            return;
        }

        log.info("Found {} tickets expiring within 7 days", expiringTickets.size());

        // TODO: Integrate with email service or push notification
        for (PurchasedTicket ticket : expiringTickets) {
            log.debug("Ticket #{} will expire on {}, member ID: {}",
                    ticket.getId(), ticket.getExpireDate(), ticket.getMember().getId());
            // In production: send notification to member
            // emailService.sendExpiryReminder(ticket);
        }

        log.info("Expiring tickets check completed");
    }
}

