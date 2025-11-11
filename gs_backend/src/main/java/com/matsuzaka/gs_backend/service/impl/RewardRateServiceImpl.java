package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.RewardRate;
import com.matsuzaka.gs_backend.model.repository.RewardRateRepository;
import com.matsuzaka.gs_backend.service.RewardRateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RewardRateServiceImpl implements RewardRateService {

    @Autowired
    private RewardRateRepository rewardRateRepository;

    @Override
    public List<RewardRate> findAll() {
        return rewardRateRepository.findAll();
    }

    @Override
    public Optional<RewardRate> findById(Long id) {
        return rewardRateRepository.findById(id);
    }

    @Override
    public RewardRate save(RewardRate rewardRate) {
        return rewardRateRepository.save(rewardRate);
    }

    @Override
    public void deleteById(Long id) {
        rewardRateRepository.deleteById(id);
    }
}
