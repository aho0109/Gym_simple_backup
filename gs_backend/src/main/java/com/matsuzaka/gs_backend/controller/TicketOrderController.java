package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.TicketOrder;
import com.matsuzaka.gs_backend.service.TicketOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ticket-orders")
public class TicketOrderController {

    private final  TicketOrderService ticketOrderService;

    public TicketOrderController(TicketOrderService ticketOrderService) {
        this.ticketOrderService = ticketOrderService;
    }


    @GetMapping
    public List<TicketOrder> getAllTicketOrders() {
        return ticketOrderService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketOrder> getTicketOrderById(@PathVariable Long id) {
        Optional<TicketOrder> ticketOrder = ticketOrderService.findById(id);
        return ticketOrder.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public TicketOrder createTicketOrder(@RequestBody TicketOrder ticketOrder) {
        return ticketOrderService.save(ticketOrder);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketOrder> updateTicketOrder(@PathVariable Long id, @RequestBody TicketOrder ticketOrderDetails) {
        Optional<TicketOrder> ticketOrderOptional = ticketOrderService.findById(id);
        if (ticketOrderOptional.isPresent()) {
            TicketOrder ticketOrder = ticketOrderOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(ticketOrderService.save(ticketOrder));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicketOrder(@PathVariable Long id) {
        if (ticketOrderService.findById(id).isPresent()) {
            ticketOrderService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
