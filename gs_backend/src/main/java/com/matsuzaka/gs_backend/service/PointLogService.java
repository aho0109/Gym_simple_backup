package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.response.PointLogResponse;
import com.matsuzaka.gs_backend.model.entity.PointLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PointLogService {
    List<PointLog> findAll();
    Optional<PointLog> findById(Long id);
    PointLog save(PointLog pointLog);
    void deleteById(Long id);

    Page<PointLogResponse> getMyPointLogs(Pageable pageable);
    List<PointLogResponse> getMyPointLogs();
}
