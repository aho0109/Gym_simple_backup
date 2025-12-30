package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.Payment;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PaymentService {
    List<Payment> findAll();
    Optional<Payment> findById(Long id);
    Payment save(Payment payment);
    void deleteById(Long id);

    /**
     * 處理綠界 (或任何金流) 的回調
     * @param params 金流商傳回的所有參數 (Form Data)
     * @return 回應給金流商的字串 (例如 "1|OK")
     */
    String processCallback(Map<String, String> params);

    /**
     * 處理 0 元訂單 (純點數折抵) 的確認
     * @param orderId 訂單 ID
     */
    void confirmZeroAmountOrder(Long orderId);

    /**
     * 測試用：手動完成訂單（繞過簽章驗證）
     * 僅供開發測試使用
     * @param orderId 訂單 ID
     */
    void manualCompleteOrder(Long orderId);
}
