package com.matsuzaka.gs_backend.model.mapper;

import com.matsuzaka.gs_backend.dto_vo.response.OrderResponse;
import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TicketOrderMapper {

    @Mapping(source = "id", target = "orderId")
    @Mapping(source = "ticketPlan.id", target = "ticketPlanId")
    @Mapping(source = "ticketPlan.title", target = "ticketPlanTitle")
    @Mapping(source = "facility", target = "facility")
    @Mapping(source = "originPrice", target = "originPrice")
    @Mapping(source = "pointRedeemed", target = "pointRedeemed")
    @Mapping(source = "finalAmount", target = "finalAmount")
    @Mapping(source = "pointReward", target = "pointReward")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createdTime", target = "createdTime")
    @Mapping(source = "expireTime", target = "expireTime")
    @Mapping(target = "paymentUrl", ignore = true) // 動態生成，在 Service 中設置
    OrderResponse toResponse(TicketOrder ticketOrder);
}