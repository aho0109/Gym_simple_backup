package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.Payment;
import com.matsuzaka.gs_backend.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        Optional<Payment> payment = paymentService.findById(id);
        return payment.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public Payment createPayment(@RequestBody Payment payment) {
        return paymentService.save(payment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(@PathVariable Long id, @RequestBody Payment paymentDetails) {
        Optional<Payment> paymentOptional = paymentService.findById(id);
        if (paymentOptional.isPresent()) {
            Payment payment = paymentOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(paymentService.save(payment));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        if (paymentService.findById(id).isPresent()) {
            paymentService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 接收綠界回調
     * 注意：MediaType 必須設為 APPLICATION_FORM_URLENCODED
     * 且 SecurityConfig 必須 permitAll 這個路徑
     */
    @PostMapping(value = "/callback", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String handleCallback(@RequestParam Map<String, String> params) {
        return paymentService.processCallback(params);
    }

    /**
     * 處理 0 元訂單的確認 (User 端呼叫)
     */
    @PostMapping("/confirm-zero/{orderId}")
    public ResponseEntity<String> confirmZeroOrder(@PathVariable Long orderId) {
        paymentService.confirmZeroAmountOrder(orderId);
        return ResponseEntity.ok("Success");
    }
}
