package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import java.util.List;
import java.util.Optional;

public interface TicketOrderService {
    List<TicketOrder> findAll();
    Optional<TicketOrder> findById(Long id);
    TicketOrder save(TicketOrder ticketOrder);
    void deleteById(Long id);
}
