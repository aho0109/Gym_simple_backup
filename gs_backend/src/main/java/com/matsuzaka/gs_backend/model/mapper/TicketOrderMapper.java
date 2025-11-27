package com.matsuzaka.gs_backend.model.mapper;

import com.matsuzaka.gs_backend.dto_vo.response.OrderResponse;
import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TicketOrderMapper {

    @Mapping(source = "id", target = "orderId")
    @Mapping(source = "finalAmount", target = "amount")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "expireTime", target = "expireTime")
    @Mapping(target = "paymentUrl", ignore = true) // 這是動態生成的，Mapper 忽略
    OrderResponse toResponse(TicketOrder ticketOrder);
}