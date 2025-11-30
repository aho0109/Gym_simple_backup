package com.matsuzaka.gs_backend.dto_vo.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * OAuth 登入請求
 */
@Data
public class OAuthLoginRequest {
    @NotBlank(message = "accessToken 不可為空")
    private String accessToken;

}





