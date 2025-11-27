package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 回傳給前端的公開回應
 * 絕對不包含 refresh token
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String accessToken;
    private Long id;
    private String name;
    private String role;
}