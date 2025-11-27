package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchasedTicketResponse {

    private Long id;
    private String facility; // "GYM" 或 "SWIM"
    private String planTitle; // 票券方案名稱 (e.g. "健身房月票")
    private LocalDate startDate;
    private LocalDate expireDate;
    private String status; // "ACTIVE", "EXPIRED", "INACTIVE"...
    private LocalDateTime paymentTime; // 購買時間
}