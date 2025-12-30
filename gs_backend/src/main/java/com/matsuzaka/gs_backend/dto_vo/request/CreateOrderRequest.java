package com.matsuzaka.gs_backend.dto_vo.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 建立訂單請求 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotNull(message = "票券方案 ID 不能為空")
    private Long ticketPlanId;

    @NotNull(message = "折抵點數不能為空")
    @Min(value = 0, message = "折抵點數不能為負數")
    private Integer pointRedeemed;
}
