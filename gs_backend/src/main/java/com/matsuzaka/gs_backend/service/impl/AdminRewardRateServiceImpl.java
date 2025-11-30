package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.request.CreateRewardRateRequest;
import com.matsuzaka.gs_backend.dto_vo.request.UpdateRewardRateRequest;
import com.matsuzaka.gs_backend.dto_vo.response.RewardRateResponse;
import com.matsuzaka.gs_backend.exception.BusinessException;
import com.matsuzaka.gs_backend.model.entity.RewardRate;
import com.matsuzaka.gs_backend.model.repository.RewardRateRepository;
import com.matsuzaka.gs_backend.model.repository.TicketPlanRepository;
import com.matsuzaka.gs_backend.service.AdminRewardRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminRewardRateServiceImpl implements AdminRewardRateService {

    private final RewardRateRepository rewardRateRepository;
    private final TicketPlanRepository ticketPlanRepository;

    @Override
    @Transactional
    public RewardRateResponse createRewardRate(CreateRewardRateRequest request) {
        RewardRate rewardRate = new RewardRate();
        rewardRate.setFacility(request.getFacility());
        rewardRate.setType(request.getType());
        rewardRate.setTitle(request.getTitle());
        rewardRate.setRule(request.getRule());
        rewardRate.setValue(request.getValue());

        RewardRate savedRate = rewardRateRepository.save(rewardRate);
        return convertToResponse(savedRate);
    }

    @Override
    @Transactional
    public RewardRateResponse updateRewardRate(Long rateId, UpdateRewardRateRequest request) {
        RewardRate rewardRate = rewardRateRepository.findById(rateId)
                .orElseThrow(() -> new BusinessException("回饋比率不存在"));

        if (request.getTitle() != null) {
            rewardRate.setTitle(request.getTitle());
        }
        if (request.getRule() != null) {
            rewardRate.setRule(request.getRule());
        }
        if (request.getValue() != null) {
            rewardRate.setValue(request.getValue());
        }

        RewardRate updatedRate = rewardRateRepository.save(rewardRate);
        return convertToResponse(updatedRate);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RewardRateResponse> getAllRewardRates(Pageable pageable) {
        Page<RewardRate> rates = rewardRateRepository.findAll(pageable);
        return rates.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RewardRateResponse> getAllRewardRatesList() {
        List<RewardRate> rates = rewardRateRepository.findAll();
        return rates.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteRewardRate(Long rateId) {
        RewardRate rewardRate = rewardRateRepository.findById(rateId)
                .orElseThrow(() -> new BusinessException("回饋比率不存在"));

        // 檢查是否有票券方案使用此回饋比率
        boolean hasPlans = ticketPlanRepository.findAll().stream()
                .anyMatch(plan -> plan.getRewardRate().getId().equals(rateId));

        if (hasPlans) {
            throw new BusinessException("此回饋比率已被票券方案使用，無法刪除");
        }

        rewardRateRepository.delete(rewardRate);
    }

    private RewardRateResponse convertToResponse(RewardRate rewardRate) {
        return RewardRateResponse.builder()
                .id(rewardRate.getId())
                .facility(rewardRate.getFacility().name())
                .type(rewardRate.getType().name())
                .title(rewardRate.getTitle())
                .rule(rewardRate.getRule())
                .value(rewardRate.getValue())
                .createdTime(rewardRate.getCreatedTime())
                .updatedTime(rewardRate.getUpdatedTime())
                .build();
    }
}

