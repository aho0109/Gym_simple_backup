package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.TicketPlan;
import com.matsuzaka.gs_backend.service.TicketPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ticket-plans")
public class TicketPlanController {

    @Autowired
    private TicketPlanService ticketPlanService;

    @GetMapping
    public List<TicketPlan> getAllTicketPlans() {
        return ticketPlanService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketPlan> getTicketPlanById(@PathVariable Long id) {
        Optional<TicketPlan> ticketPlan = ticketPlanService.findById(id);
        return ticketPlan.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public TicketPlan createTicketPlan(@RequestBody TicketPlan ticketPlan) {
        return ticketPlanService.save(ticketPlan);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketPlan> updateTicketPlan(@PathVariable Long id, @RequestBody TicketPlan ticketPlanDetails) {
        Optional<TicketPlan> ticketPlanOptional = ticketPlanService.findById(id);
        if (ticketPlanOptional.isPresent()) {
            TicketPlan ticketPlan = ticketPlanOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(ticketPlanService.save(ticketPlan));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicketPlan(@PathVariable Long id) {
        if (ticketPlanService.findById(id).isPresent()) {
            ticketPlanService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
