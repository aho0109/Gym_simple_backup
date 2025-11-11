package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.PointAccount;
import com.matsuzaka.gs_backend.model.repository.PointAccountRepository;
import com.matsuzaka.gs_backend.service.PointAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PointAccountServiceImpl implements PointAccountService {

    @Autowired
    private PointAccountRepository pointAccountRepository;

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
}
