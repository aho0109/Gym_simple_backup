package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchasedTicketRepository extends JpaRepository<PurchasedTicket, Long> {
}
