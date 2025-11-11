package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.QrInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QrInfoRepository extends JpaRepository<QrInfo, Long> {
}
