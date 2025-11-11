package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.RewardRate;
import java.util.List;
import java.util.Optional;

public interface RewardRateService {
    List<RewardRate> findAll();
    Optional<RewardRate> findById(Long id);
    RewardRate save(RewardRate rewardRate);
    void deleteById(Long id);
}
