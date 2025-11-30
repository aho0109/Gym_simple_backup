package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.QrInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QrInfoRepository extends JpaRepository<QrInfo, String> {

    /**
     * 根據 token 查詢 QR Code
     */
    Optional<QrInfo> findById(String token);
}
