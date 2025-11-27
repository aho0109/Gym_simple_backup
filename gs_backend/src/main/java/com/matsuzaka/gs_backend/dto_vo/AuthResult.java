package com.matsuzaka.gs_backend.dto_vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 僅用於 Service -> Controller 的資料傳遞
 * 包含 Access Token 和 Refresh Token (明文)
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResult {
    private String accessToken;
    private String refreshToken;
    private Long memberId;
    private String name;
    private String role;
}