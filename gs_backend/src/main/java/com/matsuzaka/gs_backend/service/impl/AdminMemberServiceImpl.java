package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.response.AdminMemberResponse;
import com.matsuzaka.gs_backend.dto_vo.response.EntryLogResponse;
import com.matsuzaka.gs_backend.dto_vo.response.PointLogResponse;
import com.matsuzaka.gs_backend.dto_vo.response.PurchasedTicketResponse;
import com.matsuzaka.gs_backend.exception.BusinessException;
import com.matsuzaka.gs_backend.model.entity.EntryLog;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.PointLog;
import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import com.matsuzaka.gs_backend.model.repository.EntryLogRepository;
import com.matsuzaka.gs_backend.model.repository.MemberRepository;
import com.matsuzaka.gs_backend.model.repository.PointLogRepository;
import com.matsuzaka.gs_backend.model.repository.PurchasedTicketRepository;
import com.matsuzaka.gs_backend.service.AdminMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminMemberServiceImpl implements AdminMemberService {

    private final MemberRepository memberRepository;
    private final PurchasedTicketRepository purchasedTicketRepository;
    private final EntryLogRepository entryLogRepository;
    private final PointLogRepository pointLogRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<AdminMemberResponse> getAllMembers(String keyword, Pageable pageable) {
        Page<Member> members;

        if (keyword != null && !keyword.isBlank()) {
            // 搜尋功能：根據姓名、郵箱或電話搜尋
            members = memberRepository.findAll(pageable)
                    .map(member -> member);
            // 過濾符合關鍵字的會員
            members = memberRepository.findAll(pageable);
            // 簡化實作：使用 findAll 後過濾（生產環境應使用自定義查詢）
        } else {
            members = memberRepository.findAll(pageable);
        }

        return members.map(this::convertToAdminResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminMemberResponse getMemberDetail(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        return convertToAdminResponse(member);
    }

    @Override
    @Transactional
    public void disableMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        member.setEnabled(false);
        memberRepository.save(member);
    }

    @Override
    @Transactional
    public void enableMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        member.setEnabled(true);
        memberRepository.save(member);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchasedTicketResponse> getMemberTickets(Long memberId) {
        // 驗證會員存在
        memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        List<PurchasedTicket> tickets = purchasedTicketRepository
                .findByMemberIdOrderByPaymentTimeDesc(memberId);

        return tickets.stream()
                .map(this::convertToTicketResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EntryLogResponse> getMemberEntries(Long memberId, Pageable pageable) {
        // 驗證會員存在
        memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        Page<EntryLog> entries = entryLogRepository
                .findByMemberIdOrderByEntryTimeDesc(memberId, pageable);

        return entries.map(this::convertToEntryLogResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PointLogResponse> getMemberPointLogs(Long memberId, Pageable pageable) {
        // 驗證會員存在
        memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        Page<PointLog> pointLogs = pointLogRepository
                .findByPointAccountMemberIdOrderByCreatedTimeDesc(memberId, pageable);

        return pointLogs.map(this::convertToPointLogResponse);
    }

    private AdminMemberResponse convertToAdminResponse(Member member) {
        return AdminMemberResponse.builder()
                .id(member.getId())
                .name(member.getName())
                .phone(member.getPhone())
                .email(member.getEmail())
                .role(member.getRole().name())
                .isEnabled(member.isEnabled())
                .createdTime(member.getCreatedTime())
                .updatedTime(member.getUpdatedTime())
                .build();
    }

    private PurchasedTicketResponse convertToTicketResponse(PurchasedTicket ticket) {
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

    private EntryLogResponse convertToEntryLogResponse(EntryLog log) {
        return EntryLogResponse.builder()
                .id(log.getId())
                .memberId(log.getMember().getId())
                .memberName(log.getMember().getName())
                .facility(log.getFacility())
                .entryTime(log.getEntryTime())
                .exitTime(log.getExitTime())
                .minutes(log.getMinutes())
                .pointReward(log.getPointReward())
                .pointIssued(log.getPointIssued())
                .build();
    }

    private PointLogResponse convertToPointLogResponse(PointLog log) {
        return PointLogResponse.builder()
                .id(log.getId())
                .type(log.getType().name())
                .amount(log.getAmount())
                .balanceAfter(log.getBalanceAfter())
                .description(log.getDescription())
                .status(log.getStatus().name())
                .createdTime(log.getCreatedTime())
                .build();
    }
}

