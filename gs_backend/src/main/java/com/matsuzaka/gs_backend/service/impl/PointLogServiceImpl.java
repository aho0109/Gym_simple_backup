package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto.response.PointLogResponse;
import com.matsuzaka.gs_backend.model.entity.PointLog;
import com.matsuzaka.gs_backend.model.repository.PointLogRepository;
import com.matsuzaka.gs_backend.service.PointLogService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PointLogServiceImpl implements PointLogService {

    private final PointLogRepository pointLogRepository;

    public  PointLogServiceImpl(PointLogRepository pointLogRepository) {
        this.pointLogRepository = pointLogRepository;
    }

    @Override
    public List<PointLog> findAll() {
        return pointLogRepository.findAll();
    }

    @Override
    public Optional<PointLog> findById(Long id) {
        return pointLogRepository.findById(id);
    }

    @Override
    public PointLog save(PointLog pointLog) {
        return pointLogRepository.save(pointLog);
    }

    @Override
    public void deleteById(Long id) {
        pointLogRepository.deleteById(id);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<PointLogResponse> getMyPointLogs(Long pointAccountId, Pageable pageable) {
        Page<PointLog> pointLogPage = pointLogRepository.findByPointAccountIdOrderByCreatedTimeDesc(pointAccountId, pageable);
        return pointLogPage.map(pointLog -> new PointLogResponse(pointLog));
    }

}
