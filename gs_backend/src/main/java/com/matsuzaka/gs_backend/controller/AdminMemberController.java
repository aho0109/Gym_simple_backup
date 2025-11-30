package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.response.AdminMemberResponse;
import com.matsuzaka.gs_backend.dto_vo.response.EntryLogResponse;
import com.matsuzaka.gs_backend.dto_vo.response.PointLogResponse;
import com.matsuzaka.gs_backend.dto_vo.response.PurchasedTicketResponse;
import com.matsuzaka.gs_backend.service.AdminMemberService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理者 - 會員管理控制器
 */
@RestController
@RequestMapping("/api/v1/admin/members")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminMemberController {

    private final AdminMemberService adminMemberService;

    /**
     * 查詢所有會員（分頁、支援搜尋）
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<AdminMemberResponse>>> getAllMembers(
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "createdTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<AdminMemberResponse> members = adminMemberService.getAllMembers(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(members));
    }

    /**
     * 查詢會員詳情
     */
    @GetMapping("/{memberId}")
    public ResponseEntity<ApiResponse<AdminMemberResponse>> getMemberDetail(
            @PathVariable Long memberId) {
        AdminMemberResponse member = adminMemberService.getMemberDetail(memberId);
        return ResponseEntity.ok(ApiResponse.success(member));
    }

    /**
     * 停用會員
     */
    @PutMapping("/{memberId}/disable")
    public ResponseEntity<ApiResponse<String>> disableMember(@PathVariable Long memberId) {
        adminMemberService.disableMember(memberId);
        return ResponseEntity.ok(ApiResponse.success("會員已停用"));
    }

    /**
     * 啟用會員
     */
    @PutMapping("/{memberId}/enable")
    public ResponseEntity<ApiResponse<String>> enableMember(@PathVariable Long memberId) {
        adminMemberService.enableMember(memberId);
        return ResponseEntity.ok(ApiResponse.success("會員已啟用"));
    }

    /**
     * 查詢會員的票券
     */
    @GetMapping("/{memberId}/tickets")
    public ResponseEntity<ApiResponse<List<PurchasedTicketResponse>>> getMemberTickets(
            @PathVariable Long memberId) {
        List<PurchasedTicketResponse> tickets = adminMemberService.getMemberTickets(memberId);
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    /**
     * 查詢會員的進場記錄
     */
    @GetMapping("/{memberId}/entries")
    public ResponseEntity<ApiResponse<Page<EntryLogResponse>>> getMemberEntries(
            @PathVariable Long memberId,
            @PageableDefault(size = 20, sort = "entryTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<EntryLogResponse> entries = adminMemberService.getMemberEntries(memberId, pageable);
        return ResponseEntity.ok(ApiResponse.success(entries));
    }

    /**
     * 查詢會員的點數異動記錄
     */
    @GetMapping("/{memberId}/point-logs")
    public ResponseEntity<ApiResponse<Page<PointLogResponse>>> getMemberPointLogs(
            @PathVariable Long memberId,
            @PageableDefault(size = 20, sort = "createdTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<PointLogResponse> pointLogs = adminMemberService.getMemberPointLogs(memberId, pageable);
        return ResponseEntity.ok(ApiResponse.success(pointLogs));
    }
}

