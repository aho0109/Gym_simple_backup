package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.AuthResult;
import com.matsuzaka.gs_backend.dto_vo.request.OAuthLoginRequest;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.OAuthService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * OAuth 登入控制器
 */
@RestController
@RequestMapping("/api/v1/oauth")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthService oAuthService;
    private final AuthService authService;

    /**
     * Google OAuth 登入
     * 前端使用 Google Sign-In 取得 ID Token 後呼叫此 API
     */
    @PostMapping("/google/login")
    public ResponseEntity<ApiResponse<AuthResult>> googleLogin(
            @Valid @RequestBody OAuthLoginRequest request) {
        AuthResult result = oAuthService.handleGoogleLogin(request.getIdToken());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 綁定 Google 帳號（需登入）
     */
    @PostMapping("/google/bind")
    public ResponseEntity<ApiResponse<String>> bindGoogle(
            @Valid @RequestBody OAuthLoginRequest request) {
        Long memberId = authService.getCurrentMemberId();
        oAuthService.bindGoogleAccount(memberId, request.getIdToken());
        return ResponseEntity.ok(ApiResponse.success("Google 帳號綁定成功"));
    }

    /**
     * 解綁 Google 帳號（需登入）
     */
    @PostMapping("/google/unbind")
    public ResponseEntity<ApiResponse<String>> unbindGoogle() {
        Long memberId = authService.getCurrentMemberId();
        oAuthService.unbindGoogleAccount(memberId);
        return ResponseEntity.ok(ApiResponse.success("Google 帳號解綁成功"));
    }
}

