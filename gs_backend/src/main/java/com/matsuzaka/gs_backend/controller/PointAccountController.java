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

    /**
     * 查詢點數異動紀錄
     */
    @GetMapping("/logs")
    @Transactional(readOnly = true)
    public ResponseEntity<List<PointLogResponse>> getMyPointLogs() {
        Member member = authService.getCurrentMemberReference();

        // 為了效能，通常只查最新的 20-50 筆，這裡先查全部 (需確認 Repository 有無對應方法)
        // 假設 Repository 支援 findByPointAccountMemberIdOrderByCreatedTimeDesc
        // 這裡我們先做一個簡單的實作，先查 Account ID 再查 Log

        Long accountId = pointAccountRepository.findByMemberId(member.getId())
                .map(PointAccount::getId)
                .orElse(null);

        if (accountId == null) {
            return ResponseEntity.ok(List.of());
        }

        List<PointLog> logs = pointLogRepository.findByPointAccountIdOrderByCreatedTimeDesc(accountId);

        List<PointLogResponse> response = logs.stream().map(log -> new PointLogResponse(
                log.getId(),
                log.getType().name(),
                log.getAmount(),
                log.getBalanceAfter(),
                log.getDescription(),
                log.getStatus().name(),
                log.getCreatedTime()
        )).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @Data
    public static class PointLogResponse {
        private String id;
        private String type;
        private BigDecimal amount;
        private BigDecimal balanceAfter;
        private String description;
        private String status;
        private LocalDateTime createdTime;

        public PointLogResponse(String id, String type, BigDecimal amount, BigDecimal balanceAfter, String description, String status, LocalDateTime createdTime) {
            this.id = id;
            this.type = type;
            this.amount = amount;
            this.balanceAfter = balanceAfter;
            this.description = description;
            this.status = status;
            this.createdTime = createdTime;
        }
    }
}
