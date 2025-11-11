package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.Payment;
import java.util.List;
import java.util.Optional;

public interface PaymentService {
    List<Payment> findAll();
    Optional<Payment> findById(Long id);
    Payment save(Payment payment);
    void deleteById(Long id);
}
