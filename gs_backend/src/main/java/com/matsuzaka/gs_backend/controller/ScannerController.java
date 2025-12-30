package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.request.ScanQrRequest;
import com.matsuzaka.gs_backend.dto_vo.response.ScanResultResponse;
import com.matsuzaka.gs_backend.service.EntryLogService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 掃描器控制器
 * 提供進出場掃描器使用的 API
 * 注意：此 API 應該由掃描器設備呼叫，建議使用獨立的認證機制（如 API Key）
 */
@RestController
@RequestMapping("/api/v1/scanner")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600) // 允許所有來源訪問掃描器 API
public class ScannerController {

    private final EntryLogService entryLogService;

    /**
     * 掃碼進場
     * 掃描器設備呼叫此 API 處理會員進場
     */
    @PostMapping("/scan-entry")
    public ResponseEntity<ApiResponse<ScanResultResponse>> scanEntry(
            @Valid @RequestBody ScanQrRequest request) {

        ScanResultResponse result = entryLogService.processEntry(
                request.getQrToken(),
                request.getScannerId()
        );

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 掃碼離場
     * 掃描器設備呼叫此 API 處理會員離場
     */
    @PostMapping("/scan-exit")
    public ResponseEntity<ApiResponse<ScanResultResponse>> scanExit(
            @Valid @RequestBody ScanQrRequest request) {

        ScanResultResponse result = entryLogService.processExit(
                request.getQrToken(),
                request.getScannerId()
        );

        return ResponseEntity.ok(ApiResponse.success(result));
    }
}

