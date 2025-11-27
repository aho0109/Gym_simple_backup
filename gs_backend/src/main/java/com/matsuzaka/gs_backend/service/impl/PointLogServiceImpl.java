package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.response.PointLogResponse;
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


    /**取得目前會員的點數紀錄分頁資料。
     * @param pointAccountId 點數帳戶 ID
     * @param pageable 分頁參數
     * @return 分頁的點數紀錄回應物件
     */
    @Override
    @Transactional(readOnly = true)
    public Page<PointLogResponse> getMyPointLogs(Long pointAccountId, Pageable pageable) {
        Long memberId = authService.getCurrentMember().getId();
        Long accountId = pointAccountRepository.findByMemberId(memberId)
                .map(PointAccount::getId)
                .orElse(null);

        return null;
    }

}
