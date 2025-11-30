package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.response.EntryLogResponse;
import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.EntryLogService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 進場記錄控制器
 * 提供使用者查詢自己的進場記錄
 */
@RestController
@RequestMapping("/api/v1/entry-logs")
@RequiredArgsConstructor
public class EntryLogController {

    private final EntryLogService entryLogService;
    private final AuthService authService;

    /**
     * 查詢我的進場記錄（分頁）
     */
    @GetMapping("/my-logs")
    public ResponseEntity<ApiResponse<Page<EntryLogResponse>>> getMyEntryLogs(
            @PageableDefault(size = 20, sort = "entryTime", direction = Sort.Direction.DESC) Pageable pageable) {

        Long memberId = authService.getCurrentMemberId();
        Page<EntryLogResponse> logs = entryLogService.getMyEntryLogs(memberId, pageable);

        return ResponseEntity.ok(ApiResponse.success(logs));
    }

    /**
     * 查詢我在特定場域的進場記錄
     */
    @GetMapping("/my-logs/{facility}")
    public ResponseEntity<ApiResponse<List<EntryLogResponse>>> getMyEntryLogsByFacility(
            @PathVariable Facility facility) {

        Long memberId = authService.getCurrentMemberId();
        List<EntryLogResponse> logs = entryLogService.getMyEntryLogsByFacility(memberId, facility);

        return ResponseEntity.ok(ApiResponse.success(logs));
    }
}

