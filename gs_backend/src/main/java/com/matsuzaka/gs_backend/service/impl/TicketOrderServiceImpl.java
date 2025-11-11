package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import com.matsuzaka.gs_backend.model.repository.TicketOrderRepository;
import com.matsuzaka.gs_backend.service.TicketOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TicketOrderServiceImpl implements TicketOrderService {

    @Autowired
    private TicketOrderRepository ticketOrderRepository;

    @Override
    public List<TicketOrder> findAll() {
        return ticketOrderRepository.findAll();
    }

    @Override
    public Optional<TicketOrder> findById(Long id) {
        return ticketOrderRepository.findById(id);
    }

    @Override
    public TicketOrder save(TicketOrder ticketOrder) {
        return ticketOrderRepository.save(ticketOrder);
    }

    @Override
    public void deleteById(Long id) {
        ticketOrderRepository.deleteById(id);
    }
}
