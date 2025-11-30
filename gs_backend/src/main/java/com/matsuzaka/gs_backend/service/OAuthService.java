package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.AuthResult;

/**
 * OAuth 登入服務
 */
public interface OAuthService {
    /**
     * 處理 Google OAuth 登入
     * @param idToken Google ID Token
     * @return 認證結果（含 JWT Token）
     */
    AuthResult handleGoogleLogin(String idToken);

    /**
     * 綁定 Google 帳號到現有會員
     * @param memberId 會員 ID
     * @param idToken  Google ID Token
     */
    void bindGoogleAccount(Long memberId, String idToken);

    /**
     * 解綁 Google 帳號
     * @param memberId 會員 ID
     */
    void unbindGoogleAccount(Long memberId);

}






