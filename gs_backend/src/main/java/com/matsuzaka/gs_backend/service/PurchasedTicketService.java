package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import java.util.List;
import java.util.Optional;

public interface PurchasedTicketService {
    List<PurchasedTicket> findAll();
    Optional<PurchasedTicket> findById(Long id);
    PurchasedTicket save(PurchasedTicket purchasedTicket);
    void deleteById(Long id);
}
