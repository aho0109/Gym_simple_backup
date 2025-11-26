package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.PointAccount;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PointAccountService {
    List<PointAccount> findAll();
    Optional<PointAccount> findById(Long id);
    PointAccount save(PointAccount pointAccount);
    void deleteById(Long id);

    /**
     * 查詢當前餘額
     */
    BigDecimal getMyBalance();
}
