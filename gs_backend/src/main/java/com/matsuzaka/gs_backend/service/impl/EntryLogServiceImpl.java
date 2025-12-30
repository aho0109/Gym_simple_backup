package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.response.EntryLogResponse;
import com.matsuzaka.gs_backend.dto_vo.response.ScanResultResponse;
import com.matsuzaka.gs_backend.exception.BusinessException;
import com.matsuzaka.gs_backend.model.entity.*;
import com.matsuzaka.gs_backend.model.repository.*;
import com.matsuzaka.gs_backend.service.EntryLogService;
import com.matsuzaka.gs_backend.service.QrInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EntryLogServiceImpl implements EntryLogService {

    private final EntryLogRepository entryLogRepository;
    private final QrInfoService qrInfoService;
    private final ScannerRepository scannerRepository;
    private final PurchasedTicketRepository purchasedTicketRepository;
    private final RewardRateRepository rewardRateRepository;
    private final PointAccountRepository pointAccountRepository;
    private final PointLogRepository pointLogRepository;

    @Override
    @Transactional
    public ScanResultResponse processEntry(String qrToken, String scannerId) {
        // 1. 驗證 QR Code
        QrInfo qrInfo = qrInfoService.validateQrCode(qrToken);
        Member member = qrInfo.getMember();

        // 2. 驗證掃描器
        Scanner scanner = scannerRepository.findById(scannerId)
                .orElseThrow(() -> new BusinessException("掃描器不存在"));

        // 3. 確認掃描器用途為「入口」
        if (scanner.getPurpose() != Purpose.ENTRY) {
            throw new BusinessException("此掃描器不是入口掃描器");
        }

        Facility facility = scanner.getFacility();

        // 4. 檢查是否有未完成的進場記錄（防止重複進場）
        //entryLogRepository.findUncompletedEntry(member.getId(), facility)
        entryLogRepository.findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(member.getId(), facility)

                .ifPresent(log -> {
                    throw new BusinessException("您在此場域已有未完成的進場記錄，請先完成離場");
                });

        // 5. 查詢會員的有效票券
        PurchasedTicket ticket = purchasedTicketRepository
                .findValidTicket(member.getId(), facility, LocalDate.now())
                .orElseThrow(() -> new BusinessException("您沒有有效的票券，請先購買"));

        // 6. 建立進場記錄
        EntryLog entryLog = new EntryLog();
        entryLog.setMember(member);
        entryLog.setTicket(ticket);
        entryLog.setFacility(facility);
        entryLog.setEntryQrInfo(qrInfo);
        entryLog.setEntryTime(LocalDateTime.now());
        entryLog.setPointIssued(false);

        entryLogRepository.save(entryLog);

        // 7. 標記 QR Code 為已使用
        qrInfoService.markAsUsed(qrToken);

        // 8. 回傳結果
        return ScanResultResponse.builder()
                .message("進場成功")
                .memberName(member.getName())
                .entryLogId(entryLog.getId())
                .build();
    }

    @Override
    @Transactional
    public ScanResultResponse processExit(String qrToken, String scannerId) {
        // 1. 驗證 QR Code
        QrInfo qrInfo = qrInfoService.validateQrCode(qrToken);
        Member member = qrInfo.getMember();

        // 2. 驗證掃描器
        Scanner scanner = scannerRepository.findById(scannerId)
                .orElseThrow(() -> new BusinessException("掃描器不存在"));

        // 3. 確認掃描器用途為「出口」
        if (scanner.getPurpose() != Purpose.EXIT) {
            throw new BusinessException("此掃描器不是出口掃描器");
        }

        Facility facility = scanner.getFacility();
        //EntryLog entryLog = entryLogRepository.findUncompletedEntry(member.getId(), facility)
        // 4. 查詢未完成的進場記錄
        EntryLog entryLog = entryLogRepository.findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(member.getId(), facility)
                .orElseThrow(() -> new BusinessException("找不到對應的進場記錄"));

        // 5. 更新離場時間
        LocalDateTime exitTime = LocalDateTime.now();
        entryLog.setExitTime(exitTime);
        entryLog.setExitQrInfo(qrInfo);

        // 6. 計算使用分鐘數
        Duration duration = Duration.between(entryLog.getEntryTime(), exitTime);
        int minutes = (int) duration.toMinutes();
        entryLog.setMinutes(minutes);

        // 7. 查詢時數回饋比率
        RewardRate rewardRate = rewardRateRepository
                .findFirstByFacilityAndType(facility, RewardRate.Type.TIME_BASED)
                .orElse(null);

        BigDecimal pointReward = BigDecimal.ZERO;

        if (rewardRate != null && minutes > 0) {
            // 8. 計算回饋點數 = 分鐘數 * 比率
            pointReward = BigDecimal.valueOf(minutes)
                    .multiply(rewardRate.getValue())
                    .setScale(1, RoundingMode.HALF_UP);

            entryLog.setRewardRate(rewardRate);
            entryLog.setPointReward(pointReward);

            // 9. 發放點數到點數帳戶
            if (pointReward.compareTo(BigDecimal.ZERO) > 0) {
                PointAccount pointAccount = pointAccountRepository
                        .findByMemberId(member.getId())
                        .orElseThrow(() -> new BusinessException("點數帳戶不存在"));

                // 增加餘額
                pointAccount.setBalance(pointAccount.getBalance().add(pointReward));
                pointAccountRepository.save(pointAccount);

                // 建立點數異動記錄
                PointLog pointLog = new PointLog();
                pointLog.setId(UUID.randomUUID().toString());
                pointLog.setPointAccount(pointAccount);
                pointLog.setType(PointLog.Type.REWARD_ENTRY);
                pointLog.setAmount(pointReward);
                pointLog.setBalanceAfter(pointAccount.getBalance());
                pointLog.setDescription(String.format("進場回饋：%s %d 分鐘",
                        facility.name(), minutes));
                pointLog.setRelatedEntryLog(entryLog);
                pointLog.setStatus(PointLog.Status.COMPLETED);
                pointLogRepository.save(pointLog);

                // 標記點數已發放
                entryLog.setPointIssued(true);
            }
        }

        entryLogRepository.save(entryLog);

        // 10. 標記 QR Code 為已使用
        qrInfoService.markAsUsed(qrToken);

        // 11. 回傳結果
        return ScanResultResponse.builder()
                .message("離場成功")
                .memberName(member.getName())
                .entryLogId(entryLog.getId())
                .minutes(minutes)
                .pointReward(pointReward)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EntryLogResponse> getMyEntryLogs(Long memberId, Pageable pageable) {
        Page<EntryLog> logs = entryLogRepository.findByMemberIdOrderByEntryTimeDesc(memberId, pageable);
        return logs.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EntryLogResponse> getMyEntryLogsByFacility(Long memberId, Facility facility) {
        List<EntryLog> logs = entryLogRepository.findByMemberIdAndFacilityOrderByEntryTimeDesc(memberId, facility);
        return logs.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 轉換 EntryLog 為 EntryLogResponse
     */
    private EntryLogResponse convertToResponse(EntryLog log) {
        return EntryLogResponse.builder()
                .id(log.getId())
                .memberId(log.getMember().getId())
                .memberName(log.getMember().getName())
                .facility(log.getFacility())
                .entryTime(log.getEntryTime())
                .exitTime(log.getExitTime())
                .minutes(log.getMinutes())
                .pointReward(log.getPointReward())
                .pointIssued(log.getPointIssued())
                .build();
    }
}
