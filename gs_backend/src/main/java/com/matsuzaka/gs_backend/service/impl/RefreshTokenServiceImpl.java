package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.RefreshToken;
import com.matsuzaka.gs_backend.model.repository.RefreshTokenRepository;
import com.matsuzaka.gs_backend.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Override
    public List<RefreshToken> findAll() {
        return refreshTokenRepository.findAll();
    }

    @Override
    public Optional<RefreshToken> findById(Long id) {
        return refreshTokenRepository.findById(id);
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public void deleteById(Long id) {
        refreshTokenRepository.deleteById(id);
    }
}
