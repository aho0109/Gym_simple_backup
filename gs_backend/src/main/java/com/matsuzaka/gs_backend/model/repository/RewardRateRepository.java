package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.RewardRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RewardRateRepository extends JpaRepository<RewardRate, Long> {
}
