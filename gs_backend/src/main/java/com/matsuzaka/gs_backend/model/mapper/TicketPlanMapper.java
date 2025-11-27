package com.matsuzaka.gs_backend.model.mapper;

import com.matsuzaka.gs_backend.dto_vo.response.PurchasedTicketResponse;
import com.matsuzaka.gs_backend.dto_vo.response.TicketPlanResponse;
import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TicketPlanMapper {

    TicketPlanResponse toResponse(TicketPlan plan);

    PurchasedTicketResponse toResponse(PurchasedTicket ticket);
}
