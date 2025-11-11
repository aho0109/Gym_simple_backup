package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.RefreshToken;
import com.matsuzaka.gs_backend.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/refresh-tokens")
public class RefreshTokenController {

    @Autowired
    private RefreshTokenService refreshTokenService;

    @GetMapping
    public List<RefreshToken> getAllRefreshTokens() {
        return refreshTokenService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RefreshToken> getRefreshTokenById(@PathVariable Long id) {
        Optional<RefreshToken> refreshToken = refreshTokenService.findById(id);
        return refreshToken.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public RefreshToken createRefreshToken(@RequestBody RefreshToken refreshToken) {
        return refreshTokenService.save(refreshToken);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RefreshToken> updateRefreshToken(@PathVariable Long id, @RequestBody RefreshToken refreshTokenDetails) {
        Optional<RefreshToken> refreshTokenOptional = refreshTokenService.findById(id);
        if (refreshTokenOptional.isPresent()) {
            RefreshToken refreshToken = refreshTokenOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(refreshTokenService.save(refreshToken));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRefreshToken(@PathVariable Long id) {
        if (refreshTokenService.findById(id).isPresent()) {
            refreshTokenService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
