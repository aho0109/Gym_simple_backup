package com.matsuzaka.gs_backend.dto_vo.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 建立訂單請求--請求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    private Long ticketPlanId;
    // 不需要 memberId，因為會從 Token 拿

    @Min(value = 0, message = "兌換點數不能為負數")
    @NotNull(message = "兌換點數不能為空")
    private Integer pointRedeemed;
}
