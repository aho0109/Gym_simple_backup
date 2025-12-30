package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.model.entity.RewardRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RewardRateRepository extends JpaRepository<RewardRate, Long> {

    /**
     * 查詢特定場域和類型的回饋比率
     * 如果有多筆，返回第一筆
     * TODO: 可能要新增欄位 active
     */
    Optional<RewardRate> findFirstByFacilityAndType(Facility facility, RewardRate.Type type);

    /**
     * 查詢特定場域的所有回饋比率
     */
    List<RewardRate> findByFacility(Facility facility);
}
