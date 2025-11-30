package com.matsuzaka.gs_backend.dto_vo.request;

import com.matsuzaka.gs_backend.model.entity.Facility;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 使用者產生 QR Code 的請求
 */
@Data
public class GenerateQrRequest {

    @NotNull(message = "場域類型不可為空")
    private Facility facility;
}

