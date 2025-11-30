package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.response.AdminMemberResponse;
import com.matsuzaka.gs_backend.dto_vo.response.EntryLogResponse;
import com.matsuzaka.gs_backend.dto_vo.response.PointLogResponse;
import com.matsuzaka.gs_backend.dto_vo.response.PurchasedTicketResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 管理者 - 會員管理服務
 */
public interface AdminMemberService {

    /**
     * 查詢所有會員（分頁、支援搜尋）
     */
    Page<AdminMemberResponse> getAllMembers(String keyword, Pageable pageable);

    /**
     * 查詢會員詳情
     */
    AdminMemberResponse getMemberDetail(Long memberId);

    /**
     * 停用會員
     */
    void disableMember(Long memberId);

    /**
     * 啟用會員
     */
    void enableMember(Long memberId);

    /**
     * 查詢會員的票券
     */
    List<PurchasedTicketResponse> getMemberTickets(Long memberId);

    /**
     * 查詢會員的進場記錄
     */
    Page<EntryLogResponse> getMemberEntries(Long memberId, Pageable pageable);

    /**
     * 查詢會員的點數異動記錄
     */
    Page<PointLogResponse> getMemberPointLogs(Long memberId, Pageable pageable);
}

