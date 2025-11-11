package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import com.matsuzaka.gs_backend.model.repository.PurchasedTicketRepository;
import com.matsuzaka.gs_backend.service.PurchasedTicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PurchasedTicketServiceImpl implements PurchasedTicketService {

    @Autowired
    private PurchasedTicketRepository purchasedTicketRepository;

    @Override
    public List<PurchasedTicket> findAll() {
        return purchasedTicketRepository.findAll();
    }

    @Override
    public Optional<PurchasedTicket> findById(Long id) {
        return purchasedTicketRepository.findById(id);
    }

    @Override
    public PurchasedTicket save(PurchasedTicket purchasedTicket) {
        return purchasedTicketRepository.save(purchasedTicket);
    }

    @Override
    public void deleteById(Long id) {
        purchasedTicketRepository.deleteById(id);
    }
}
