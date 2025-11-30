package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto_vo.response.QrCodeResponse;
import com.matsuzaka.gs_backend.exception.BusinessException;
import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.QrInfo;
import com.matsuzaka.gs_backend.model.repository.MemberRepository;
import com.matsuzaka.gs_backend.model.repository.QrInfoRepository;
import com.matsuzaka.gs_backend.service.QrInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QrInfoServiceImpl implements QrInfoService {

    private final QrInfoRepository qrInfoRepository;
    private final MemberRepository memberRepository;

    // QR Code 有效期限（秒）
    private static final int QR_CODE_VALIDITY_SECONDS = 15;

    @Override
    @Transactional
    public QrCodeResponse generateQrCode(Long memberId, Facility facility) {
        // 1. 查詢會員
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        // 2. 產生 UUID token
        String token = UUID.randomUUID().toString();

        // 3. 設定時間
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireTime = now.plusSeconds(QR_CODE_VALIDITY_SECONDS);

        // 4. 建立 QrInfo 實體
        QrInfo qrInfo = new QrInfo();
        qrInfo.setId(token);
        qrInfo.setMember(member);
        qrInfo.setIssuedTime(now);
        qrInfo.setExpireTime(expireTime);
        qrInfo.setIsUsed(false);

        // 5. 儲存
        qrInfoRepository.save(qrInfo);

        // 6. 回傳 Response
        return QrCodeResponse.builder()
                .token(token)
                .issuedTime(now)
                .expireTime(expireTime)
                .remainingSeconds((long) QR_CODE_VALIDITY_SECONDS)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public QrInfo validateQrCode(String token) {
        // 1. 查詢 QrInfo
        QrInfo qrInfo = qrInfoRepository.findById(token)
                .orElseThrow(() -> new BusinessException("無效的 QR Code"));

        // 2. 檢查是否已使用
        if (qrInfo.getIsUsed()) {
            throw new BusinessException("此 QR Code 已被使用");
        }

        // 3. 檢查是否過期
        if (LocalDateTime.now().isAfter(qrInfo.getExpireTime())) {
            throw new BusinessException("QR Code 已過期，請重新產生");
        }

        return qrInfo;
    }

    @Override
    @Transactional
    public void markAsUsed(String token) {
        QrInfo qrInfo = qrInfoRepository.findById(token)
                .orElseThrow(() -> new BusinessException("QR Code 不存在"));

        qrInfo.setIsUsed(true);
        qrInfoRepository.save(qrInfo);
    }
}
