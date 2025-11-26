package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.PointAccount;
import com.matsuzaka.gs_backend.model.repository.PointAccountRepository;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.PointAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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
     * 查詢使用者當前餘額
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getMyBalance() {
        Member member = authService.getCurrentMemberReference();
        return pointAccountRepository.findByMemberId(member.getId())
                .map(PointAccount::getBalance)
                .orElse(BigDecimal.ZERO);
    }


}
