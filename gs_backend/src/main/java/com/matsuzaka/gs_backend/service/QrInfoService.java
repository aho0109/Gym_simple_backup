package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.QrInfo;
import java.util.List;
import java.util.Optional;

public interface QrInfoService {
    List<QrInfo> findAll();
    Optional<QrInfo> findById(Long id);
    QrInfo save(QrInfo qrInfo);
    void deleteById(Long id);
}
