package com.matsuzaka.gs_backend.dto_vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 中央點數平台使用者資訊回應
 * 這是從中央點數平台 API 取得的使用者資料
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CentralPointUserInfo {

    /**
     * 中央點數平台的使用者 ID
     */
    private String userId;

    /**
     * 使用者名稱
     */
    private String name;

    /**
     * 使用者 Email
     */
    private String email;

    /**
     * 使用者手機號碼（可選）
     */
    private String phone;

    /**
     * 中央點數平台的點數餘額（可選，用於顯示）
     */
    private Integer centralPointBalance;
}

