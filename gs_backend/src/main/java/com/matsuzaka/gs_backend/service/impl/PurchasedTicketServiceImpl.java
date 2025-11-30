package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.response.PurchasedTicketResponse;
import com.matsuzaka.gs_backend.exception.BusinessException;
import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import com.matsuzaka.gs_backend.model.repository.PurchasedTicketRepository;
import com.matsuzaka.gs_backend.service.PurchasedTicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchasedTicketServiceImpl implements PurchasedTicketService {

    private final PurchasedTicketRepository purchasedTicketRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PurchasedTicketResponse> getMyTickets(Long memberId) {
        List<PurchasedTicket> tickets = purchasedTicketRepository.findByMemberIdOrderByPaymentTimeDesc(memberId);
        return tickets.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchasedTicketResponse> getMyTicketsByFacility(Long memberId, Facility facility) {
        List<PurchasedTicket> tickets = purchasedTicketRepository.findByMemberIdOrderByPaymentTimeDesc(memberId);
        return tickets.stream()
                .filter(ticket -> ticket.getFacility() == facility)
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchasedTicketResponse> getMyTicketsByFacilityAndStatus(
            Long memberId, Facility facility, String status) {
        List<PurchasedTicket> tickets = purchasedTicketRepository.findByMemberIdOrderByPaymentTimeDesc(memberId);

        PurchasedTicket.Status targetStatus = PurchasedTicket.Status.valueOf(status.toUpperCase());

        return tickets.stream()
                .filter(ticket -> ticket.getFacility() == facility && ticket.getStatus() == targetStatus)
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void pauseTicket(Long ticketId, Long memberId) {
        PurchasedTicket ticket = purchasedTicketRepository.findById(ticketId)
                .orElseThrow(() -> new BusinessException("票券不存在"));

        // 驗證票券所有權
        if (!ticket.getMember().getId().equals(memberId)) {
            throw new BusinessException("無權操作此票券");
        }

        // 只能暫停 ACTIVE 狀態的票券
        if (ticket.getStatus() != PurchasedTicket.Status.ACTIVE) {
            throw new BusinessException("只能暫停有效的票券");
        }

        ticket.setStatus(PurchasedTicket.Status.INACTIVE);
        purchasedTicketRepository.save(ticket);
    }

    @Override
    @Transactional
    public void resumeTicket(Long ticketId, Long memberId) {
        PurchasedTicket ticket = purchasedTicketRepository.findById(ticketId)
                .orElseThrow(() -> new BusinessException("票券不存在"));

        // 驗證票券所有權
        if (!ticket.getMember().getId().equals(memberId)) {
            throw new BusinessException("無權操作此票券");
        }

        // 只能恢復 INACTIVE 狀態的票券
        if (ticket.getStatus() != PurchasedTicket.Status.INACTIVE) {
            throw new BusinessException("只能恢復已暫停的票券");
        }

        // 檢查是否過期
        if (ticket.getExpireDate().isBefore(LocalDate.now())) {
            throw new BusinessException("票券已過期，無法恢復");
        }

        ticket.setStatus(PurchasedTicket.Status.ACTIVE);
        purchasedTicketRepository.save(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public PurchasedTicketResponse getTicketDetail(Long ticketId, Long memberId) {
        PurchasedTicket ticket = purchasedTicketRepository.findById(ticketId)
                .orElseThrow(() -> new BusinessException("票券不存在"));

        // 驗證票券所有權
        if (!ticket.getMember().getId().equals(memberId)) {
            throw new BusinessException("無權查看此票券");
        }

        return convertToResponse(ticket);
    }

    /**
     * 轉換 PurchasedTicket 為 PurchasedTicketResponse
     */
    private PurchasedTicketResponse convertToResponse(PurchasedTicket ticket) {
        PurchasedTicketResponse response = new PurchasedTicketResponse();
        response.setId(ticket.getId());
        response.setFacility(ticket.getFacility().name());
        response.setPlanTitle(ticket.getTicketPlan().getTitle());
        response.setStartDate(ticket.getStartDate());
        response.setExpireDate(ticket.getExpireDate());
        response.setStatus(ticket.getStatus().name());
        response.setPaymentTime(ticket.getPaymentTime());
        return response;
    }
}
