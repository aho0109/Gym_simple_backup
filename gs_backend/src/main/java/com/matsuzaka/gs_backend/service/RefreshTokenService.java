package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.RefreshToken;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenService {
    List<RefreshToken> findAll();
    Optional<RefreshToken> findById(Long id);
    RefreshToken save(RefreshToken refreshToken);
    void deleteById(Long id);
}
