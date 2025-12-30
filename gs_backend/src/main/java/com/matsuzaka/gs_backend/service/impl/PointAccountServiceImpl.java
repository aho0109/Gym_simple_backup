package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.response.PointAccountResponse;
import com.matsuzaka.gs_backend.exception.ResourceNotFoundException;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.PointAccount;
import com.matsuzaka.gs_backend.model.repository.PointAccountRepository;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.PointAccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PointAccountServiceImpl implements PointAccountService {

    private final PointAccountRepository pointAccountRepository;
    private final AuthService authService;

    public PointAccountServiceImpl(PointAccountRepository pointAccountRepository, AuthService authService) {
        this.pointAccountRepository = pointAccountRepository;
        this.authService = authService;
    }

    @Override
    public List<PointAccount> findAll() {
        return pointAccountRepository.findAll();
    }

    @Override
    public Optional<PointAccount> findById(Long id) {
        return pointAccountRepository.findById(id);
    }

    @Override
    public PointAccount save(PointAccount pointAccount) {
        return pointAccountRepository.save(pointAccount);
    }

    @Override
    public void deleteById(Long id) {
        pointAccountRepository.deleteById(id);
    }

    /**
     * 查詢我的點數帳戶
     */
    @Override
    @Transactional(readOnly = true)
    public PointAccountResponse getMyPointAccount() {
        Member member = authService.getCurrentMemberReference();
        PointAccount account = pointAccountRepository.findByMemberId(member.getId())
                .orElseThrow(() -> new ResourceNotFoundException("點數帳戶不存在"));

        return new PointAccountResponse(
                account.getId(),
                account.getBalance(),
                account.getUpdatedTime(),
                null  // PointAccount 沒有 createdTime
        );
    }

    /**
     * 查詢使用者當前餘額
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getMyBalance() {
        Member member = authService.getCurrentMemberReference();
        System.out.println(member.getName());
        return pointAccountRepository.findByMemberId(member.getId())
                .map(PointAccount::getBalance)
                .orElse(BigDecimal.ZERO);
    }


}
