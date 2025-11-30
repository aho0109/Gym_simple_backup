package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.response.EntryLogResponse;
import com.matsuzaka.gs_backend.dto_vo.response.ScanResultResponse;
import com.matsuzaka.gs_backend.model.entity.Facility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 進場記錄服務介面
 */
public interface EntryLogService {

    /**
     * 處理進場掃碼
     * @param qrToken QR Code token
     * @param scannerId 掃描器 ID
     * @return 掃碼結果
     */
    ScanResultResponse processEntry(String qrToken, String scannerId);

    /**
     * 處理離場掃碼
     * @param qrToken QR Code token
     * @param scannerId 掃描器 ID
     * @return 掃碼結果
     */
    ScanResultResponse processExit(String qrToken, String scannerId);

    /**
     * 查詢會員的進場記錄（分頁）
     * @param memberId 會員 ID
     * @param pageable 分頁參數
     * @return 進場記錄列表
     */
    Page<EntryLogResponse> getMyEntryLogs(Long memberId, Pageable pageable);

    /**
     * 查詢會員在特定場域的進場記錄
     * @param memberId 會員 ID
     * @param facility 場域類型
     * @return 進場記錄列表
     */
    List<EntryLogResponse> getMyEntryLogsByFacility(Long memberId, Facility facility);
}
