package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.request.GenerateQrRequest;
import com.matsuzaka.gs_backend.dto_vo.response.QrCodeResponse;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.QrInfoService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * QR Code 控制器
 * 提供使用者產生一次性 QR Code 的功能
 */
@RestController
@RequestMapping("/api/v1/qr")
@RequiredArgsConstructor
public class QrInfoController {

    private final QrInfoService qrInfoService;
    private final AuthService authService;

    /**
     * 產生一次性 QR Code（15 秒有效）
     * 使用者端呼叫，用於進出場
     */
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<QrCodeResponse>> generateQrCode(
            @Valid @RequestBody GenerateQrRequest request) {

        // 取得當前登入會員 ID
        Long memberId = authService.getCurrentMemberId();

        // 產生 QR Code
        QrCodeResponse response = qrInfoService.generateQrCode(memberId, request.getFacility());

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
