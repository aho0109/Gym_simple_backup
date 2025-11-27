package com.matsuzaka.gs_backend.dto_vo.request;

import lombok.Data;

/**
 * refresh token 請求DTO
 */
@Data
public class RefreshTokenRequest {
    private String refreshToken;
}