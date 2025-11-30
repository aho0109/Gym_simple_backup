package com.matsuzaka.gs_backend.dto_vo.response;

import com.matsuzaka.gs_backend.model.entity.Facility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 進場記錄回應
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntryLogResponse {

    private Long id;
    private Long memberId;
    private String memberName;
    private Facility facility;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Integer minutes;
    private BigDecimal pointReward;
    private Boolean pointIssued;
}

