package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.response.PointLogResponse;
import com.matsuzaka.gs_backend.exception.ResourceNotFoundException;
import com.matsuzaka.gs_backend.model.entity.PointAccount;
import com.matsuzaka.gs_backend.model.entity.PointLog;
import com.matsuzaka.gs_backend.model.mapper.PointLogMapper;
import com.matsuzaka.gs_backend.model.repository.PointAccountRepository;
import com.matsuzaka.gs_backend.model.repository.PointLogRepository;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.PointLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PointLogServiceImpl implements PointLogService {

    private final PointLogRepository pointLogRepository;
    private final PointAccountRepository pointAccountRepository;
    private final AuthService authService;
    private final PointLogMapper pointLogMapper;

    public  PointLogServiceImpl(
            PointLogRepository pointLogRepository,
            PointAccountRepository pointAccountRepository,
            AuthService authService,
            PointLogMapper pointLogMapper) {
        this.pointLogRepository = pointLogRepository;
        this.pointAccountRepository = pointAccountRepository;
        this.authService = authService;
        this.pointLogMapper = pointLogMapper;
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


    /**
     * 取得目前會員的點數紀錄分頁資料。
     * @param pageable 分頁參數
     * @return 分頁的點數紀錄回應物件
     */
    @Override
    @Transactional(readOnly = true)
    public Page<PointLogResponse> getMyPointLogs(Pageable pageable) {
        // 取得目前會員（安全防護）
        Long memberId = authService.getCurrentMember().getId();
        Long accountId = pointAccountRepository.findByMemberId(memberId)
                .map(PointAccount::getId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到該會員的點數帳戶")); // 例外處理

        // 查詢分頁資料
        Page<PointLog> logPage = pointLogRepository.findByPointAccountIdOrderByCreatedTimeDesc(accountId, pageable);

        // 使用 mapstruct 做 DTO 映射
        return logPage.map(pointLogMapper::toResponse);
    }

    /** 查詢目前會員的所有點數紀錄（不分頁） */
    @Transactional(readOnly = true)
    public List<PointLogResponse> getMyPointLogs() {
        Long memberId = authService.getCurrentMember().getId();
        Long accountId = pointAccountRepository.findByMemberId(memberId)
                .map(PointAccount::getId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到該會員的點數帳戶"));

        List<PointLog> logList = pointLogRepository.findByPointAccountIdOrderByCreatedTimeDesc(accountId);

        return pointLogMapper.toResponseList(logList);
    }

}
