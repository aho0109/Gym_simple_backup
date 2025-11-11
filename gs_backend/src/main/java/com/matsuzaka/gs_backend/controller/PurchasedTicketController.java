package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.PurchasedTicket;
import com.matsuzaka.gs_backend.service.PurchasedTicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/purchased-tickets")
public class PurchasedTicketController {

    @Autowired
    private PurchasedTicketService purchasedTicketService;

    @GetMapping
    public List<PurchasedTicket> getAllPurchasedTickets() {
        return purchasedTicketService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchasedTicket> getPurchasedTicketById(@PathVariable Long id) {
        Optional<PurchasedTicket> purchasedTicket = purchasedTicketService.findById(id);
        return purchasedTicket.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public PurchasedTicket createPurchasedTicket(@RequestBody PurchasedTicket purchasedTicket) {
        return purchasedTicketService.save(purchasedTicket);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PurchasedTicket> updatePurchasedTicket(@PathVariable Long id, @RequestBody PurchasedTicket purchasedTicketDetails) {
        Optional<PurchasedTicket> purchasedTicketOptional = purchasedTicketService.findById(id);
        if (purchasedTicketOptional.isPresent()) {
            PurchasedTicket purchasedTicket = purchasedTicketOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(purchasedTicketService.save(purchasedTicket));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePurchasedTicket(@PathVariable Long id) {
        if (purchasedTicketService.findById(id).isPresent()) {
            purchasedTicketService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
