//package com.matsuzaka.gs_backend.service.impl;
//
//import com.matsuzaka.gs_backend.model.entity.Scanner;
//import com.matsuzaka.gs_backend.model.repository.ScannerRepository;
//import com.matsuzaka.gs_backend.service.ScannerService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class ScannerServiceImpl implements ScannerService {
//
//    private final ScannerRepository scannerRepository;
//
//    public ScannerServiceImpl(ScannerRepository scannerRepository) {
//        this.scannerRepository = scannerRepository;
//    }
//
//    @Override
//    public List<Scanner> findAll() {
//        return scannerRepository.findAll();
//    }
//    @Override
//    public Optional<Scanner> findById(Long id) {
//        return scannerRepository.findById(id);
//    }
//    @Override
//    public Scanner save(Scanner scanner) {
//        return scannerRepository.save(scanner);
//    }
//    @Override
//    public void deleteById(Long id) {
//        scannerRepository.deleteById(id);
//    }
//
//    @Transactional // 整個方法是一個事務
//    public ScanResponse handleScan(ScanRequest request) {
//
//        // 1. 驗證並「消耗」QR Code
//        // SELECT * FROM qr_info WHERE id = ? FOR UPDATE
//        QrInfo qr = qrRepo.findById(request.getQrToken())
//                .orElseThrow(() -> new ApiException(404, "QR_CODE_NOT_FOUND"));
//
//        if (qr.isUsed()) {
//            throw new ApiException(410, "QR_CODE_USED"); // HTTP 410 Gone
//        }
//        if (qr.getExpireTime().isBefore(now())) {
//            throw new ApiException(400, "QR_CODE_EXPIRED");
//        }
//
//        // (關鍵) 立即消耗，防止重放攻擊
//        qr.setUsed(true);
//        qrRepo.save(qr);
//        // ------------------------------------
//        // 自此, 此 QR Code 永久失效
//        // ------------------------------------
//
//        // 2. 判斷掃描器意圖
//        Scanner scanner = scannerRepo.findById(request.getScannerId())
//                .orElseThrow(() -> new ApiException(500, "SCANNER_NOT_FOUND"));
//
//        Member member = qr.getMember();
//        Facility facility = scanner.getFacility(); // e.g., 'GYM'
//
//        // 3. 分派任務 (Branching Logic)
//        if (scanner.getPurpose() == "ENTRY") {
//
//            // 執行入場邏輯
//            return handleEntryLogic(member, facility, qr);
//
//        } else { // purpose == "EXIT"
//
//            // 執行出場邏輯
//            return handleExitLogic(member, facility, qr);
//        }
//    }
//
//// --- 私有方法 ---
//
//    private ScanResponse handleEntryLogic(Member member, Facility facility, QrInfo qr) {
//        // 檢查 1: 是否已在場?
//        if (entryLogRepo.existsByMemberAndFacilityAndExitTimeIsNull(member, facility)) {
//            throw new ApiException(400, "ALREADY_INSIDE", "您已在場內");
//        }
//
//        // 檢查 2: 是否有有效票券?
//        PurchasedTicket ticket = purchasedTicketRepo
//                .findValidTicket(member.getId(), facility, "ACTIVE", LocalDate.now())
//                .orElseThrow(() -> new ApiException(400, "TICKET_INVALID", "您沒有有效的票券"));
//
//        // 執行: 建立入場記錄
//        EntryLog log = new EntryLog();
//        log.setMember(member);
//        log.setTicket(ticket);
//        log.setFacility(facility);
//        log.setEntryQrInfoId(qr.getId());
//        log.setEntryTime(now());
//        entryLogRepo.save(log);
//
//        return new ScanResponse("SUCCESS", "ENTRY_GRANTED", "歡迎入場", ...);
//    }
//
//    private ScanResponse handleExitLogic(Member member, Facility facility, QrInfo qr) {
//        // 檢查 1: 是否未進場?
//        EntryLog log = entryLogRepo
//                .findActiveLog(member.getId(), facility, "GYM") // 找 exit_time IS NULL 的那筆
//                .orElseThrow(() -> new ApiException(400, "NOT_INSIDE", "您尚未進場"));
//
//        // 執行: 更新出場記錄
//        log.setExitTime(now());
//        log.setExitQrInfoId(qr.getId());
//        log.setMinutes( /* 計算分鐘數 */ );
//
//        // (重要) 點數計算
//        RewardRate rate = rewardRateRepo.find(facility, "TIME_BASED");
//        log.setRewardRate(rate);
//        log.setPointReward(log.getMinutes() * rate.getValue());
//        log.setPointIssued(false); // 標記為「待發放」
//
//        entryLogRepo.save(log);
//
//        // (注意) 點數發放 (point_log 寫入) 應該由另一個排程器
//        // (Scheduler) 異步處理 (撈 point_issued = false 的記錄)，
//        // 避免此 API 超時。
//
//        return new ScanResponse("SUCCESS", "EXIT_GRANTED", "感謝使用", ...);
//    }
//
//
//}
