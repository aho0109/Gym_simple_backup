package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.RewardRate;
import com.matsuzaka.gs_backend.service.RewardRateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/reward-rates")
public class RewardRateController {

    @Autowired
    private RewardRateService rewardRateService;

    @GetMapping
    public List<RewardRate> getAllRewardRates() {
        return rewardRateService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RewardRate> getRewardRateById(@PathVariable Long id) {
        Optional<RewardRate> rewardRate = rewardRateService.findById(id);
        return rewardRate.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public RewardRate createRewardRate(@RequestBody RewardRate rewardRate) {
        return rewardRateService.save(rewardRate);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RewardRate> updateRewardRate(@PathVariable Long id, @RequestBody RewardRate rewardRateDetails) {
        Optional<RewardRate> rewardRateOptional = rewardRateService.findById(id);
        if (rewardRateOptional.isPresent()) {
            RewardRate rewardRate = rewardRateOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(rewardRateService.save(rewardRate));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRewardRate(@PathVariable Long id) {
        if (rewardRateService.findById(id).isPresent()) {
            rewardRateService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
