package com.matsuzaka.gs_backend.dto_vo.response;

/**
 *會員資訊回應（管理者視角）
 */

import java.time.LocalDateTime;

import lombok.NoArgsConstructor;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AdminMemberResponse {
    private LocalDateTime updatedTime;
    private LocalDateTime createdTime;
    private Boolean isEnabled;
    private String role;
    private String email;
    private String phone;
    private String name;
    private Long id;
}




