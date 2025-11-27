package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.PointAccount;
import com.matsuzaka.gs_backend.model.repository.PointAccountRepository;
import com.matsuzaka.gs_backend.model.repository.PointLogRepository;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.PointAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/point-accounts")
public class PointAccountController {

    private final PointAccountRepository pointAccountRepository;
    private final PointLogRepository pointLogRepository;
    private final AuthService authService;
    private final PointAccountService pointAccountService;

    public PointAccountController(PointAccountRepository pointAccountRepository,
                                  PointLogRepository pointLogRepository,
                                  AuthService authService, PointAccountService pointAccountService) {
        this.pointAccountRepository = pointAccountRepository;
        this.pointLogRepository = pointLogRepository;
        this.authService = authService;
        this.pointAccountService = pointAccountService;
    }


    @GetMapping
    public List<PointAccount> getAllPointAccounts() {
        return pointAccountService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PointAccount> getPointAccountById(@PathVariable Long id) {
        Optional<PointAccount> pointAccount = pointAccountService.findById(id);
        return pointAccount.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public PointAccount createPointAccount(@RequestBody PointAccount pointAccount) {
        return pointAccountService.save(pointAccount);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PointAccount> updatePointAccount(@PathVariable Long id, @RequestBody PointAccount pointAccountDetails) {
        Optional<PointAccount> pointAccountOptional = pointAccountService.findById(id);
        if (pointAccountOptional.isPresent()) {
            PointAccount pointAccount = pointAccountOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(pointAccountService.save(pointAccount));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePointAccount(@PathVariable Long id) {
        if (pointAccountService.findById(id).isPresent()) {
            pointAccountService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    /**
     * 查詢使用者當前餘額
     */
    @GetMapping("/balance")
    @Transactional(readOnly = true)
    public ResponseEntity<BigDecimal> getMyBalance() {
        BigDecimal balance = pointAccountService.getMyBalance();
        return ResponseEntity.ok(balance);
    }
}
